package com.smartcode.scheduler.config;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;

/**
 * Utility that builds a composite JWT validator for Azure AD tokens.
 *
 * Validates:
 *  - Token timestamps (exp / nbf / iat)  ← JwtTimestampValidator (built-in)
 *  - Audience claim matches your clientId ← JwtClaimValidator
 */
public class AzureJwtValidators {

    private AzureJwtValidators() {}

    /**
     * @param clientId  Your Azure AD app (client) ID — the expected value in the 'aud' claim
     */
    public static OAuth2TokenValidator<Jwt> createDefaultWithAudience(String clientId) {
        OAuth2TokenValidator<Jwt> timestampValidator = new JwtTimestampValidator();
        OAuth2TokenValidator<Jwt> audienceValidator  = new JwtClaimValidator<>(
            JwtClaimNames.AUD,
            aud -> aud != null && aud.toString().contains(clientId)
        );
        return new DelegatingOAuth2TokenValidator<>(timestampValidator, audienceValidator);
    }
}
