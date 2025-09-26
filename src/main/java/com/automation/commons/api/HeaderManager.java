package com.automation.commons.api;

import okhttp3.Headers;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages HTTP headers for API requests including authentication
 */
public class HeaderManager {
    private final Map<String, String> baseHeaders;
    private final Map<String, String> authHeaders;

    public HeaderManager() {
        this.baseHeaders = new HashMap<>();
        this.authHeaders = new HashMap<>();
        initializeDefaultHeaders();
    }

    /**
     * Initialize default headers
     */
    private void initializeDefaultHeaders() {
        baseHeaders.put("Content-Type", "application/json");
        baseHeaders.put("Accept", "application/json");
        baseHeaders.put("User-Agent", "Automation-Commons/1.0.0");
    }

    /**
     * Get basic headers without authentication
     * @return Headers object
     */
    public Headers getBasicHeaders() {
        return Headers.of(baseHeaders);
    }

    /**
     * Get headers with authentication
     * @return Headers object with auth
     */
    public Headers getAuthHeaders() {
        Map<String, String> allHeaders = new HashMap<>(baseHeaders);
        allHeaders.putAll(authHeaders);
        return Headers.of(allHeaders);
    }

    /**
     * Set session-based authentication
     * @param sessionKey session key (e.g., "Authorization", "X-Session-Token")
     * @param sessionValue session value
     * @return this instance for method chaining
     */
    public HeaderManager setSessionAuth(String sessionKey, String sessionValue) {
        authHeaders.put(sessionKey, sessionValue);
        return this;
    }

    /**
     * Set Bearer token authentication
     * @param token bearer token
     * @return this instance for method chaining
     */
    public HeaderManager setBearerToken(String token) {
        authHeaders.put("Authorization", "Bearer " + token);
        return this;
    }

    /**
     * Set Basic authentication
     * @param credentials base64 encoded credentials
     * @return this instance for method chaining
     */
    public HeaderManager setBasicAuth(String credentials) {
        authHeaders.put("Authorization", "Basic " + credentials);
        return this;
    }

    /**
     * Set API key authentication
     * @param keyName API key header name (e.g., "X-API-Key")
     * @param keyValue API key value
     * @return this instance for method chaining
     */
    public HeaderManager setApiKey(String keyName, String keyValue) {
        authHeaders.put(keyName, keyValue);
        return this;
    }

    /**
     * Add custom header to base headers
     * @param name header name
     * @param value header value
     * @return this instance for method chaining
     */
    public HeaderManager addBaseHeader(String name, String value) {
        baseHeaders.put(name, value);
        return this;
    }

    /**
     * Add custom header to auth headers
     * @param name header name
     * @param value header value
     * @return this instance for method chaining
     */
    public HeaderManager addAuthHeader(String name, String value) {
        authHeaders.put(name, value);
        return this;
    }

    /**
     * Set Content-Type header
     * @param contentType content type (e.g., "application/json", "application/xml")
     * @return this instance for method chaining
     */
    public HeaderManager setContentType(String contentType) {
        baseHeaders.put("Content-Type", contentType);
        return this;
    }

    /**
     * Set Accept header
     * @param accept accept type
     * @return this instance for method chaining
     */
    public HeaderManager setAccept(String accept) {
        baseHeaders.put("Accept", accept);
        return this;
    }

    /**
     * Clear all authentication headers
     * @return this instance for method chaining
     */
    public HeaderManager clearAuth() {
        authHeaders.clear();
        return this;
    }

    /**
     * Clear all headers
     * @return this instance for method chaining
     */
    public HeaderManager clearAll() {
        baseHeaders.clear();
        authHeaders.clear();
        initializeDefaultHeaders();
        return this;
    }

    /**
     * Get custom headers with additional headers
     * @param additionalHeaders additional headers to include
     * @param includeAuth whether to include authentication headers
     * @return Headers object
     */
    public Headers getCustomHeaders(Map<String, String> additionalHeaders, boolean includeAuth) {
        Map<String, String> allHeaders = new HashMap<>(baseHeaders);
        
        if (includeAuth) {
            allHeaders.putAll(authHeaders);
        }
        
        if (additionalHeaders != null) {
            allHeaders.putAll(additionalHeaders);
        }
        
        return Headers.of(allHeaders);
    }

    /**
     * Create a new HeaderManager instance with copied settings
     * @return new HeaderManager instance
     */
    public HeaderManager copy() {
        HeaderManager copy = new HeaderManager();
        copy.baseHeaders.putAll(this.baseHeaders);
        copy.authHeaders.putAll(this.authHeaders);
        return copy;
    }
}