package com.smartcode.scheduler.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

/**
 * Binds all Azure-related properties from application.yml.
 *
 * application.yml example:
 * ─────────────────────────────────────────────
 * scheduler:
 *   azure:
 *     key-vault:
 *       url: https://my-vault.vault.azure.net/
 *       client-id-secret-name: scheduler-client-id
 *       client-secret-secret-name: scheduler-client-secret
 *       tenant-id-secret-name: scheduler-tenant-id
 *     token:
 *       scope: https://graph.microsoft.com/.default
 *       cache-expiry-seconds: 3300      # 55 min (tokens live 60 min)
 * ─────────────────────────────────────────────
 */
@Configuration
@ConfigurationProperties(prefix = "scheduler.azure")
@Validated
public class AzureSchedulerProperties {

    private final KeyVault keyVault = new KeyVault();
    private final Token    token    = new Token();

    // ── inner: key vault ─────────────────────────────────────────────────────

    public static class KeyVault {

        /** Full Key Vault URI, e.g. https://my-vault.vault.azure.net/ */
        @NotBlank
        private String url;

        /** Name of the Key Vault secret that holds the AAD client-id. */
        private String clientIdSecretName     = "scheduler-client-id";

        /** Name of the Key Vault secret that holds the AAD client-secret. */
        private String clientSecretSecretName = "scheduler-client-secret";

        /** Name of the Key Vault secret that holds the AAD tenant-id. */
        private String tenantIdSecretName     = "scheduler-tenant-id";

        public String getUrl()                      { return url; }
        public void   setUrl(String url)            { this.url = url; }

        public String getClientIdSecretName()                      { return clientIdSecretName; }
        public void   setClientIdSecretName(String v)              { this.clientIdSecretName = v; }

        public String getClientSecretSecretName()                  { return clientSecretSecretName; }
        public void   setClientSecretSecretName(String v)          { this.clientSecretSecretName = v; }

        public String getTenantIdSecretName()                      { return tenantIdSecretName; }
        public void   setTenantIdSecretName(String v)              { this.tenantIdSecretName = v; }
    }

    // ── inner: token ─────────────────────────────────────────────────────────

    public static class Token {

        /**
         * OAuth2 scope requested from Azure AD.
         * Use "https://<resource>/.default" for client-credentials flow.
         */
        @NotBlank
        private String scope = "https://graph.microsoft.com/.default";

        /**
         * How long (seconds) a cached token is considered valid.
         * Azure AD tokens typically expire in 3600 s; default is 3300 s (55 min)
         * to give a safety buffer.
         */
        private int cacheExpirySeconds = 3300;

        public String getScope()                    { return scope; }
        public void   setScope(String scope)        { this.scope = scope; }

        public int  getCacheExpirySeconds()         { return cacheExpirySeconds; }
        public void setCacheExpirySeconds(int v)    { this.cacheExpirySeconds = v; }
    }

    // ── accessors ─────────────────────────────────────────────────────────────

    public KeyVault getKeyVault() { return keyVault; }
    public Token    getToken()    { return token;    }
}
