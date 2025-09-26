package com.automation.commons.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP API client with support for GET, POST, PUT, DELETE operations
 * Uses HttpClient interface for flexibility with different HTTP implementations
 */
public class ApiClient {
    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    
    private final HttpClient httpClient;
    private final ApiConfig config;
    private final HeaderManager headerManager;
    
    /**
     * Constructor with default configuration (uses best available HTTP client)
     */
    public ApiClient() {
        this(new Builder());
    }
    
    /**
     * Constructor with custom configuration
     * @param config API configuration
     */
    public ApiClient(ApiConfig config) {
        this(new Builder().config(config));
    }
    
    /**
     * Constructor with custom HTTP client
     * @param httpClient custom HTTP client implementation
     */
    public ApiClient(HttpClient httpClient) {
        this(new Builder().httpClient(httpClient));
    }
    
    /**
     * Constructor with custom HTTP client and configuration
     * @param httpClient custom HTTP client implementation
     * @param config API configuration
     */
    public ApiClient(HttpClient httpClient, ApiConfig config) {
        this(new Builder().httpClient(httpClient).config(config));
    }
    
    /**
     * Private constructor for builder pattern
     * @param builder ApiClient builder
     */
    private ApiClient(Builder builder) {
        this.config = builder.config != null ? builder.config : new ApiConfig();
        this.headerManager = builder.headerManager != null ? builder.headerManager : new HeaderManager();
        this.httpClient = builder.httpClient != null ? builder.httpClient : HttpClientFactory.createBestAvailableClient();
        
        // Configure timeouts (convert seconds to milliseconds)
        if (config.getConnectTimeout() > 0) {
            httpClient.setConnectTimeout(config.getConnectTimeout() * 1000L);
        }
        if (config.getReadTimeout() > 0) {
            httpClient.setReadTimeout(config.getReadTimeout() * 1000L);
        }
        if (config.getWriteTimeout() > 0) {
            httpClient.setWriteTimeout(config.getWriteTimeout() * 1000L);
        }
    }
    

    
    /**
     * Execute GET request
     * @param endpoint API endpoint
     * @return API response
     */
    public ApiResponse get(String endpoint) {
        return get(endpoint, null, null);
    }
    
    /**
     * Execute GET request with query parameters
     * @param endpoint API endpoint
     * @param queryParams query parameters
     * @return API response
     */
    public ApiResponse get(String endpoint, Map<String, String> queryParams) {
        return get(endpoint, queryParams, null);
    }
    
    /**
     * Execute GET request with query parameters and custom headers
     * @param endpoint API endpoint
     * @param queryParams query parameters
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse get(String endpoint, Map<String, String> queryParams, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint, queryParams);
        HttpRequest request = buildRequest(url, "GET", null, null, customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute POST request with JSON body
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @return API response
     */
    public ApiResponse post(String endpoint, String jsonBody) {
        return post(endpoint, jsonBody, null);
    }
    
    /**
     * Execute POST request with JSON body and custom headers
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse post(String endpoint, String jsonBody, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildRequest(url, "POST", jsonBody, "application/json", customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute POST request with form data
     * @param endpoint API endpoint
     * @param formData form data
     * @return API response
     */
    public ApiResponse postForm(String endpoint, Map<String, String> formData) {
        return postForm(endpoint, formData, null);
    }
    
    /**
     * Execute POST request with form data and custom headers
     * @param endpoint API endpoint
     * @param formData form data
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse postForm(String endpoint, Map<String, String> formData, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildFormRequest(url, "POST", formData, customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute PUT request with JSON body
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @return API response
     */
    public ApiResponse put(String endpoint, String jsonBody) {
        return put(endpoint, jsonBody, null);
    }
    
    /**
     * Execute PUT request with JSON body and custom headers
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse put(String endpoint, String jsonBody, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildRequest(url, "PUT", jsonBody, "application/json", customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute PATCH request with JSON body
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @return API response
     */
    public ApiResponse patch(String endpoint, String jsonBody) {
        return patch(endpoint, jsonBody, null);
    }
    
    /**
     * Execute PATCH request with JSON body and custom headers
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse patch(String endpoint, String jsonBody, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildRequest(url, "PATCH", jsonBody, "application/json", customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute DELETE request
     * @param endpoint API endpoint
     * @return API response
     */
    public ApiResponse delete(String endpoint) {
        return delete(endpoint, null);
    }
    
    /**
     * Execute DELETE request with custom headers
     * @param endpoint API endpoint
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse delete(String endpoint, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildRequest(url, "DELETE", null, null, customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute DELETE request with JSON body
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @return API response
     */
    public ApiResponse deleteWithBody(String endpoint, String jsonBody) {
        return deleteWithBody(endpoint, jsonBody, null);
    }
    
    /**
     * Execute DELETE request with JSON body and custom headers
     * @param endpoint API endpoint
     * @param jsonBody JSON request body
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse deleteWithBody(String endpoint, String jsonBody, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildRequest(url, "DELETE", jsonBody, "application/json", customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Execute custom request with XML body
     * @param method HTTP method
     * @param endpoint API endpoint
     * @param xmlBody XML request body
     * @return API response
     */
    public ApiResponse requestWithXml(String method, String endpoint, String xmlBody) {
        return requestWithXml(method, endpoint, xmlBody, null);
    }
    
    /**
     * Execute custom request with XML body and custom headers
     * @param method HTTP method
     * @param endpoint API endpoint
     * @param xmlBody XML request body
     * @param customHeaders custom headers
     * @return API response
     */
    public ApiResponse requestWithXml(String method, String endpoint, String xmlBody, Map<String, String> customHeaders) {
        String url = config.buildFullUrl(endpoint);
        HttpRequest request = buildRequest(url, method.toUpperCase(), xmlBody, "application/xml", customHeaders);
        return executeRequest(request);
    }
    
    /**
     * Build HTTP request
     * @param url request URL
     * @param method HTTP method
     * @param body request body (can be null)
     * @param contentType content type (can be null)
     * @param customHeaders custom headers
     * @return built request
     */
    private HttpRequest buildRequest(String url, String method, String body, String contentType, Map<String, String> customHeaders) {
        Map<String, String> allHeaders = new HashMap<>();
        
        // Add default headers
        okhttp3.Headers defaultHeaders = headerManager.getAuthHeaders();
        for (String name : defaultHeaders.names()) {
            allHeaders.put(name, defaultHeaders.get(name));
        }
        
        // Add content type if provided
        if (contentType != null && body != null) {
            allHeaders.put("Content-Type", contentType);
        }
        
        // Add custom headers (will override default headers if same key)
        if (customHeaders != null) {
            allHeaders.putAll(customHeaders);
        }
        
        return new HttpRequest(url, method, body, allHeaders);
    }
    
    /**
     * Build HTTP form request
     * @param url request URL
     * @param method HTTP method
     * @param formData form data
     * @param customHeaders custom headers
     * @return built request
     */
    private HttpRequest buildFormRequest(String url, String method, Map<String, String> formData, Map<String, String> customHeaders) {
        Map<String, String> allHeaders = new HashMap<>();
        
        // Add default headers
        okhttp3.Headers defaultHeaders = headerManager.getAuthHeaders();
        for (String name : defaultHeaders.names()) {
            allHeaders.put(name, defaultHeaders.get(name));
        }
        
        // Add form content type
        allHeaders.put("Content-Type", "application/x-www-form-urlencoded");
        
        // Add custom headers (will override default headers if same key)
        if (customHeaders != null) {
            allHeaders.putAll(customHeaders);
        }
        
        return new HttpRequest(url, method, formData, allHeaders);
    }
    
    /**
     * Execute HTTP request and return API response
     * @param request HTTP request
     * @return API response
     */
    private ApiResponse executeRequest(HttpRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing {} request to: {}", request.getMethod(), request.getUrl());
            
            HttpResponse response = httpClient.execute(request);
            long responseTime = System.currentTimeMillis() - startTime;
            
            ApiResponse apiResponse = new ApiResponse(
                    response.getStatusCode(),
                    response.getBody(),
                    response.getHeaders(),
                    responseTime,
                    request.getUrl(),
                    request.getMethod()
            );
            
            logger.debug("Response received: {} in {}ms", 
                    response.getStatusCode(), responseTime);
            
            return apiResponse;
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("Request failed: {} {}", request.getMethod(), request.getUrl(), e);
            
            // Return error response
            return new ApiResponse(
                    -1, // Error code
                    "Request failed: " + e.getMessage(),
                    null,
                    responseTime,
                    request.getUrl(),
                    request.getMethod()
            );
        }
    }
    
    /**
     * Execute HTTP request using legacy method calls
     * @param url request URL
     * @param method HTTP method
     * @param headers request headers
     * @param queryParams query parameters (for GET)
     * @param body request body
     * @param formData form data (for form requests)
     * @return API response
     */
    private ApiResponse executeLegacyRequest(String url, String method, Map<String, String> headers, 
                                           Map<String, String> queryParams, String body, Map<String, String> formData) {
        switch (method.toUpperCase()) {
            case "GET":
                return httpClient.get(url, headers, queryParams);
            case "POST":
                if (formData != null) {
                    return httpClient.postForm(url, headers, formData);
                } else {
                    return httpClient.post(url, headers, body);
                }
            case "PUT":
                return httpClient.put(url, headers, body);
            case "PATCH":
                return httpClient.patch(url, headers, body);
            case "DELETE":
                if (body != null) {
                    return httpClient.deleteWithBody(url, headers, body);
                } else {
                    return httpClient.delete(url, headers);
                }
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
    }
    
    /**
     * Get API configuration
     * @return API configuration
     */
    public ApiConfig getConfig() {
        return config;
    }
    
    /**
     * Get header manager
     * @return header manager
     */
    public HeaderManager getHeaderManager() {
        return headerManager;
    }
    
    /**
     * Close the HTTP client and release resources
     */
    public void close() {
        if (httpClient != null) {
            httpClient.close();
        }
    }
    
    /**
     * Builder pattern for creating ApiClient with fluent configuration
     */
    public static class Builder {
        private ApiConfig config = new ApiConfig();
        private HeaderManager headerManager = new HeaderManager();
        private HttpClient httpClient;
        
        public Builder config(ApiConfig config) {
            this.config = config;
            return this;
        }
        
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }
        
        public Builder baseUrl(String baseUrl) {
            if (config == null) config = new ApiConfig();
            config.setBaseUrl(baseUrl);
            return this;
        }
        
        public Builder connectTimeout(long timeoutMs) {
            if (config == null) config = new ApiConfig();
            config.setConnectTimeout((int) timeoutMs);
            return this;
        }
        
        public Builder readTimeout(long timeoutMs) {
            if (config == null) config = new ApiConfig();
            config.setReadTimeout((int) timeoutMs);
            return this;
        }
        
        public Builder writeTimeout(long timeoutMs) {
            if (config == null) config = new ApiConfig();
            config.setWriteTimeout((int) timeoutMs);
            return this;
        }
        
        public Builder addHeader(String name, String value) {
            if (headerManager == null) headerManager = new HeaderManager();
            headerManager.addAuthHeader(name, value);
            return this;
        }
        
        public Builder bearerToken(String token) {
            if (headerManager == null) headerManager = new HeaderManager();
            headerManager.setBearerToken(token);
            return this;
        }
        
        public Builder basicAuth(String credentials) {
            if (headerManager == null) headerManager = new HeaderManager();
            headerManager.setBasicAuth(credentials);
            return this;
        }
        
        public Builder apiKey(String keyName, String keyValue) {
            if (headerManager == null) headerManager = new HeaderManager();
            headerManager.setApiKey(keyName, keyValue);
            return this;
        }
        
        public Builder sessionAuth(String sessionKey, String sessionValue) {
            if (headerManager == null) headerManager = new HeaderManager();
            headerManager.setSessionAuth(sessionKey, sessionValue);
            return this;
        }
        
        public ApiClient build() {
            return new ApiClient(this);
        }
    }
}