package com.smartcode.scheduler.application.azure;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.azure.security.keyvault.secrets.models.KeyVaultSecret;
import com.smartcode.scheduler.config.AzureSchedulerProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Thin wrapper around the Azure Key Vault SDK.
 *
 * Authentication uses {@code DefaultAzureCredential}, which resolves in order:
 *   1. Environment variables (AZURE_CLIENT_ID, AZURE_CLIENT_SECRET, AZURE_TENANT_ID)
 *   2. Workload Identity (AKS)
 *   3. Managed Identity (App Service / VM)
 *   4. Azure CLI  → used automatically in local development after `az login`
 *
 * No explicit credential management needed; the SDK handles rotation and retry.
 *
 * Required Maven dependencies:
 * ──────────────────────────────────────────────────────────────────────────────
 * <dependency>
 *   <groupId>com.azure</groupId>
 *   <artifactId>azure-security-keyvault-secrets</artifactId>
 *   <version>4.8.2</version>
 * </dependency>
 * <dependency>
 *   <groupId>com.azure</groupId>
 *   <artifactId>azure-identity</artifactId>
 *   <version>1.12.1</version>
 * </dependency>
 * ──────────────────────────────────────────────────────────────────────────────
 */
@Service
public class AzureKeyVaultService {

    private static final Logger log = LoggerFactory.getLogger(AzureKeyVaultService.class);

    private final SecretClient secretClient;

    @Autowired
    public AzureKeyVaultService(AzureSchedulerProperties props) {
        this.secretClient = new SecretClientBuilder()
                .vaultUrl(props.getKeyVault().getUrl())
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient();

        log.info("AzureKeyVaultService initialised → vault: {}", props.getKeyVault().getUrl());
    }

    /**
     * Fetches a secret value by name from Key Vault.
     *
     * @param secretName the name of the secret (NOT the full URL)
     * @return the secret value as a plain string
     * @throws AzureKeyVaultException if the secret does not exist or is disabled
     */
    public String getSecret(String secretName) {
        log.debug("Fetching secret '{}' from Key Vault", secretName);
        try {
            KeyVaultSecret secret = secretClient.getSecret(secretName);
            if (secret == null || secret.getValue() == null) {
                throw new AzureKeyVaultException(
                    "Secret '" + secretName + "' not found or has no value in Key Vault");
            }
            log.debug("Secret '{}' fetched successfully", secretName);
            return secret.getValue();
        } catch (AzureKeyVaultException e) {
            throw e;
        } catch (Exception e) {
            throw new AzureKeyVaultException(
                "Failed to fetch secret '" + secretName + "' from Key Vault: " + e.getMessage(), e);
        }
    }

    // ── custom exception ──────────────────────────────────────────────────────

    public static class AzureKeyVaultException extends RuntimeException {
        public AzureKeyVaultException(String msg)            { super(msg); }
        public AzureKeyVaultException(String msg, Throwable cause) { super(msg, cause); }
    }
}
