package com.smartcode.scheduler.config;

import com.smartcode.scheduler.security.ApiKeyAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // enables @PreAuthorize used in JobController
public class SecurityConfig {

    // --- Azure AD / Managed Identity properties ---
    // Set in application.properties:
    //   azure.tenant-id=<your-tenant-id>
    //   azure.client-id=<your-client-id>
    //   api.key=<your-secret-api-key>

    @Value("${azure.tenant-id}")
    private String tenantId;

    @Value("${azure.client-id}")
    private String clientId;

    @Value("${api.key}")
    private String apiKey;

    /**
     * Main security filter chain.
     *
     * Authentication order:
     *   1. X-API-KEY header  →  ApiKeyAuthFilter (stateless, sets SecurityContext)
     *   2. Bearer JWT        →  Spring OAuth2 Resource Server (Azure AD token)
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // Register API Key filter BEFORE the standard username/password filter
        http.addFilterBefore(apiKeyAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        http
            // Disable CSRF — REST API with stateless tokens
            .csrf(csrf -> csrf.disable())

            // Stateless session — no HttpSession
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                // Actuator health/info endpoints — open (adjust as needed)
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                // Swagger / OpenAPI docs — open
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()
                // All scheduler endpoints require authentication
                // Fine-grained authority checks are done via @PreAuthorize in JobController
                .requestMatchers("/scheduler/**").authenticated()
                .anyRequest().authenticated()
            )

            // Azure AD JWT validation via OAuth2 Resource Server
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            );

        return http.build();
    }

    // -------------------------------------------------------------------------
    // API Key Filter Bean
    // -------------------------------------------------------------------------

    @Bean
    public ApiKeyAuthFilter apiKeyAuthFilter() {
        return new ApiKeyAuthFilter(apiKey);
    }

    // -------------------------------------------------------------------------
    // Azure AD JWT Decoder
    //
    // Uses the tenant-specific JWKS endpoint so tokens issued by your Azure AD
    // tenant (including Managed Identity tokens) are validated automatically.
    // -------------------------------------------------------------------------
    @Bean
    @Profile("!local & !test")   // skip real decoder in local/test profiles
    public JwtDecoder jwtDecoder() {
        String jwkSetUri = String.format(
            "https://login.microsoftonline.com/%s/discovery/v2.0/keys", tenantId
        );
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        decoder.setJwtValidator(AzureJwtValidators.createDefaultWithAudience(clientId));
        return decoder;
    }
    // -------------------------------------------------------------------------
    // JWT → GrantedAuthority converter
    //
    // Maps Azure AD roles claim  (e.g. "JOBDETAILSENTITY_READ") directly to
    // Spring Security authorities so @PreAuthorize("hasAnyAuthority(...)") works.
    // -------------------------------------------------------------------------

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        // Azure AD puts app roles in the "roles" claim (not "scope")
        authoritiesConverter.setAuthoritiesClaimName("roles");
        // No prefix — keeps authority names like "JOBDETAILSENTITY_READ" as-is
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }
    
    @Bean
    @Profile({"local", "test"})   // ✅ mock decoder for local/test — accepts any token
    public JwtDecoder localJwtDecoder() {
        return token -> {
            // Accept any token locally — return a dummy Jwt
            return org.springframework.security.oauth2.jwt.Jwt.withTokenValue(token)
                .header("alg", "none")
                .claim("roles", java.util.List.of("JOBDETAILSENTITY_READ",
                                                   "JOBDETAILSENTITY_CREATE",
                                                   "JOBDETAILSENTITY_UPDATE",
                                                   "JOBDETAILSENTITY_DELETE"))
                .issuedAt(java.time.Instant.now())
                .expiresAt(java.time.Instant.now().plusSeconds(3600))
                .build();
        };
    }
}
