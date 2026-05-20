package com.smartcode.scheduler.application.azure;

import com.smartcode.scheduler.config.AzureSchedulerProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Obtains a Bearer token from Azure AD using the OAuth2 client-credentials flow.
 *
 * Flow:
 *   1. Fetch clientId, clientSecret, tenantId from Azure Key Vault.
 *   2. POST to https://login.microsoftonline.com/{tenantId}/oauth2/v2.0/token
 *   3. Cache the token until (now + cacheExpirySeconds) to avoid hammering AAD.
 *   4. On cache miss or expiry, repeat from step 1 (secrets may have rotated).
 *
 * Thread-safety: a ReentrantLock ensures only one thread refreshes the token
 * at a time; all others wait and then use the freshly cached value.
 */
@Service
public class AzureTokenService implements IAzureTokenService {

    private static final Logger log = LoggerFactory.getLogger(AzureTokenService.class);

    private static final String AAD_TOKEN_URL_TEMPLATE =
            "https://login.microsoftonline.com/%s/oauth2/v2.0/token";

    @Autowired
    private AzureKeyVaultService keyVaultService;

    @Autowired
    private AzureSchedulerProperties props;

    // ── token cache ───────────────────────────────────────────────────────────

    private volatile String  cachedToken;
    private volatile Instant tokenExpiresAt = Instant.EPOCH;
    private final    ReentrantLock lock = new ReentrantLock();

    // ── RestTemplate (stateless, safe to share) ───────────────────────────────

    private final RestTemplate restTemplate = new RestTemplate();

    // ── public API ────────────────────────────────────────────────────────────

    /**
     * Returns a valid Bearer token, fetching a new one from AAD if the cache
     * has expired.
     *
     * @return Bearer token string (without the "Bearer " prefix)
     */
    @Override
    public String getBearerToken() {
        // Fast path: cached token still valid
        if (isCacheValid()) {
            log.debug("Returning cached AAD token (expires at {})", tokenExpiresAt);
            return cachedToken;
        }

        // Slow path: refresh under lock so only one thread calls AAD
        lock.lock();
        try {
            // Double-check after acquiring lock
            if (isCacheValid()) {
                return cachedToken;
            }
            log.info("AAD token cache expired or empty — fetching new token");
            refreshToken();
            return cachedToken;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Forces a token refresh regardless of cache state.
     * Useful after a 401 response from a downstream service.
     */
    @Override
    public String forceRefresh() {
        lock.lock();
        try {
            log.info("Forcing AAD token refresh");
            tokenExpiresAt = Instant.EPOCH;    // invalidate cache
            refreshToken();
            return cachedToken;
        } finally {
            lock.unlock();
        }
    }

    // ── private helpers ───────────────────────────────────────────────────────

    private boolean isCacheValid() {
        return cachedToken != null && Instant.now().isBefore(tokenExpiresAt);
    }

    /**
     * 1. Pulls credentials from Key Vault.
     * 2. POSTs to AAD token endpoint.
     * 3. Stores token and expiry in cache fields.
     */
    private void refreshToken() {
        // Step 1 — fetch credentials from Key Vault (always fetch fresh; secrets may rotate)
        AzureSchedulerProperties.KeyVault kv = props.getKeyVault();
        String clientId     = keyVaultService.getSecret(kv.getClientIdSecretName());
        String clientSecret = keyVaultService.getSecret(kv.getClientSecretSecretName());
        String tenantId     = keyVaultService.getSecret(kv.getTenantIdSecretName());

        log.debug("Credentials fetched from Key Vault — requesting token for scope: {}",
                  props.getToken().getScope());

        // Step 2 — POST to AAD
        String tokenUrl = String.format(AAD_TOKEN_URL_TEMPLATE, tenantId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type",    "client_credentials");
        body.add("client_id",     clientId);
        body.add("client_secret", clientSecret);
        body.add("scope",         props.getToken().getScope());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Object>> response =
                    restTemplate.postForEntity(tokenUrl, request, (Class<Map<String, Object>>)(Class<?>) Map.class);

            if (response.getBody() == null || !response.getBody().containsKey("access_token")) {
                throw new AzureTokenException("AAD response did not contain access_token");
            }

            Map<String, Object> responseBody = response.getBody();

            // Step 3 — cache
            cachedToken    = (String) responseBody.get("access_token");
            tokenExpiresAt = Instant.now()
                               .plusSeconds(props.getToken().getCacheExpirySeconds());

            log.info("AAD token refreshed successfully. Cached until {}", tokenExpiresAt);

        } catch (AzureTokenException e) {
            throw e;
        } catch (Exception e) {
            throw new AzureTokenException("Failed to obtain AAD token: " + e.getMessage(), e);
        }
    }

    // ── custom exception ──────────────────────────────────────────────────────

    public static class AzureTokenException extends RuntimeException {
        public AzureTokenException(String msg)                  { super(msg); }
        public AzureTokenException(String msg, Throwable cause) { super(msg, cause); }
    }
}
