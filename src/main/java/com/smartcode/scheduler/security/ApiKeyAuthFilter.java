package com.smartcode.scheduler.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Checks for the X-API-KEY header on every request.
 *
 * If the key matches the configured value, a fully-authenticated principal is
 * placed into the SecurityContext with ALL job authorities granted — allowing
 * any @PreAuthorize check in JobController to pass.
 *
 * If a Bearer JWT is present instead, this filter is skipped (no X-API-KEY
 * header) and the OAuth2 resource server handles authentication normally.
 */
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-KEY";

    // Authorities that match every @PreAuthorize rule in JobController
    private static final List<SimpleGrantedAuthority> API_KEY_AUTHORITIES = List.of(
        new SimpleGrantedAuthority("JOBDETAILSENTITY_READ"),
        new SimpleGrantedAuthority("JOBDETAILSENTITY_CREATE"),
        new SimpleGrantedAuthority("JOBDETAILSENTITY_UPDATE"),
        new SimpleGrantedAuthority("JOBDETAILSENTITY_DELETE")
    );

    private final String validApiKey;

    public ApiKeyAuthFilter(String validApiKey) {
        this.validApiKey = validApiKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String providedKey = request.getHeader(API_KEY_HEADER);

        if (providedKey == null) {
            // No API key header — let the next filter (JWT) handle it
            filterChain.doFilter(request, response);
            return;
        }

        if (!validApiKey.equals(providedKey)) {
            // Key present but wrong → reject immediately
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.getWriter().write("Invalid API Key");
            return;
        }

        // Valid API key — set authentication in SecurityContext
        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken("api-key-client", null, API_KEY_AUTHORITIES);

        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
    }
}
