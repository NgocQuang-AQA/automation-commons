package com.automation.commons.api;

import com.automation.commons.util.ConfigManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration manager for API endpoints and URLs
 */
public class ApiConfig {
    private String baseUrl;
    private final Map<String, String> endpoints;
    private final ConfigManager configManager;
    
    // Default timeout values
    private int connectTimeout = 30; // seconds
    private int readTimeout = 60; // seconds
    private int writeTimeout = 60; // seconds

    public ApiConfig() {
        this.endpoints = new HashMap<>();
        this.configManager = new ConfigManager();
        loadDefaultConfig();
    }

    public ApiConfig(String baseUrl) {
        this();
        this.baseUrl = baseUrl;
    }

    /**
     * Load default configuration from properties file
     */
    private void loadDefaultConfig() {
        // Load from application.properties if available
        this.baseUrl = configManager.getProperty("api.base.url", "http://localhost:8080");
        this.connectTimeout = Integer.parseInt(configManager.getProperty("api.connect.timeout", "30"));
        this.readTimeout = Integer.parseInt(configManager.getProperty("api.read.timeout", "60"));
        this.writeTimeout = Integer.parseInt(configManager.getProperty("api.write.timeout", "60"));
    }

    /**
     * Set base URL for API
     * @param baseUrl base URL
     * @return this instance for method chaining
     */
    public ApiConfig setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return this;
    }

    /**
     * Get base URL
     * @return base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Add endpoint configuration
     * @param name endpoint name
     * @param path endpoint path
     * @return this instance for method chaining
     */
    public ApiConfig addEndpoint(String name, String path) {
        String cleanPath = path.startsWith("/") ? path : "/" + path;
        endpoints.put(name, cleanPath);
        return this;
    }

    /**
     * Get endpoint path by name
     * @param name endpoint name
     * @return endpoint path
     */
    public String getEndpoint(String name) {
        return endpoints.get(name);
    }

    /**
     * Get full URL for endpoint
     * @param endpointName endpoint name
     * @return full URL
     */
    public String getFullUrl(String endpointName) {
        String endpoint = endpoints.get(endpointName);
        if (endpoint == null) {
            throw new IllegalArgumentException("Endpoint not found: " + endpointName);
        }
        return baseUrl + endpoint;
    }

    /**
     * Get full URL with path parameters
     * @param endpointName endpoint name
     * @param pathParams path parameters to replace in URL
     * @return full URL with parameters
     */
    public String getFullUrl(String endpointName, Object... pathParams) {
        String url = getFullUrl(endpointName);
        return String.format(url, pathParams);
    }

    /**
     * Build URL with query parameters
     * @param endpointName endpoint name
     * @param queryParams query parameters
     * @return full URL with query parameters
     */
    public String getFullUrlWithQuery(String endpointName, Map<String, String> queryParams) {
        String url = getFullUrl(endpointName);
        if (queryParams == null || queryParams.isEmpty()) {
            return url;
        }
        
        StringBuilder urlBuilder = new StringBuilder(url);
        urlBuilder.append("?");
        
        boolean first = true;
        for (Map.Entry<String, String> param : queryParams.entrySet()) {
            if (!first) {
                urlBuilder.append("&");
            }
            urlBuilder.append(param.getKey()).append("=").append(param.getValue());
            first = false;
        }
        
        return urlBuilder.toString();
    }

    /**
     * Build full URL for endpoint (alias for getFullUrl)
     * @param endpoint endpoint path or name
     * @return full URL
     */
    public String buildFullUrl(String endpoint) {
        // If endpoint is already a full URL, return as is
        if (endpoint.startsWith("http://") || endpoint.startsWith("https://")) {
            return endpoint;
        }
        // If endpoint starts with /, treat as direct path
        if (endpoint.startsWith("/")) {
            return baseUrl + endpoint;
        }
        // Otherwise, treat as endpoint name
        return getFullUrl(endpoint);
    }

    /**
     * Build full URL for endpoint with query parameters
     * @param endpoint endpoint path or name
     * @param queryParams query parameters
     * @return full URL with query parameters
     */
    public String buildFullUrl(String endpoint, Map<String, String> queryParams) {
        String url = buildFullUrl(endpoint);
        if (queryParams == null || queryParams.isEmpty()) {
            return url;
        }
        
        StringBuilder urlBuilder = new StringBuilder(url);
        urlBuilder.append("?");
        
        boolean first = true;
        for (Map.Entry<String, String> param : queryParams.entrySet()) {
            if (!first) {
                urlBuilder.append("&");
            }
            urlBuilder.append(param.getKey()).append("=").append(param.getValue());
            first = false;
        }
        
        return urlBuilder.toString();
    }

    /**
     * Set connection timeout
     * @param seconds timeout in seconds
     * @return this instance for method chaining
     */
    public ApiConfig setConnectTimeout(int seconds) {
        this.connectTimeout = seconds;
        return this;
    }

    /**
     * Set read timeout
     * @param seconds timeout in seconds
     * @return this instance for method chaining
     */
    public ApiConfig setReadTimeout(int seconds) {
        this.readTimeout = seconds;
        return this;
    }

    /**
     * Set write timeout
     * @param seconds timeout in seconds
     * @return this instance for method chaining
     */
    public ApiConfig setWriteTimeout(int seconds) {
        this.writeTimeout = seconds;
        return this;
    }

    /**
     * Get connection timeout
     * @return timeout in seconds
     */
    public int getConnectTimeout() {
        return connectTimeout;
    }

    /**
     * Get read timeout
     * @return timeout in seconds
     */
    public int getReadTimeout() {
        return readTimeout;
    }

    /**
     * Get write timeout
     * @return timeout in seconds
     */
    public int getWriteTimeout() {
        return writeTimeout;
    }

    /**
     * Check if endpoint exists
     * @param name endpoint name
     * @return true if exists
     */
    public boolean hasEndpoint(String name) {
        return endpoints.containsKey(name);
    }

    /**
     * Remove endpoint
     * @param name endpoint name
     * @return this instance for method chaining
     */
    public ApiConfig removeEndpoint(String name) {
        endpoints.remove(name);
        return this;
    }

    /**
     * Get all configured endpoints
     * @return map of endpoint names and paths
     */
    public Map<String, String> getAllEndpoints() {
        return new HashMap<>(endpoints);
    }

    /**
     * Clear all endpoints
     * @return this instance for method chaining
     */
    public ApiConfig clearEndpoints() {
        endpoints.clear();
        return this;
    }

    /**
     * Create a builder for common REST endpoints
     * @param resourceName resource name (e.g., "users", "products")
     * @return this instance for method chaining
     */
    public ApiConfig addRestEndpoints(String resourceName) {
        String basePath = "/" + resourceName;
        addEndpoint(resourceName + ".list", basePath);
        addEndpoint(resourceName + ".create", basePath);
        addEndpoint(resourceName + ".get", basePath + "/{0}");
        addEndpoint(resourceName + ".update", basePath + "/{0}");
        addEndpoint(resourceName + ".delete", basePath + "/{0}");
        return this;
    }

    @Override
    public String toString() {
        return String.format("ApiConfig{baseUrl='%s', endpoints=%d, connectTimeout=%ds, readTimeout=%ds, writeTimeout=%ds}",
                baseUrl, endpoints.size(), connectTimeout, readTimeout, writeTimeout);
    }
}