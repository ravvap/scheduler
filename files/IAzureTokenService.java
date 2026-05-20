package com.smartcode.scheduler.application.azure;

/**
 * Contract for obtaining a Bearer token for downstream service calls
 * made by Quartz-scheduled jobs.
 */
public interface IAzureTokenService {

    /**
     * Returns a valid Bearer token (without "Bearer " prefix).
     * The implementation caches the token and only fetches a new one
     * when it is about to expire.
     */
    String getBearerToken();

    /**
     * Forces a token refresh, bypassing the cache.
     * Call this after receiving a 401 from a downstream service.
     */
    String forceRefresh();
}
