package com.automation.commons.api;

import okhttp3.Headers;
import okhttp3.Response;

import java.io.IOException;
import java.util.Map;

/**
 * Wrapper class for API response containing response data and metadata
 */
public class ApiResponse {
    private final int statusCode;
    private final String body;
    private final Headers headers;
    private final long responseTime;
    private final boolean isSuccessful;
    private final String url;
    private final String method;

    public ApiResponse(Response response, long responseTime) throws IOException {
        this.statusCode = response.code();
        this.body = response.body() != null ? response.body().string() : "";
        this.headers = response.headers();
        this.responseTime = responseTime;
        this.isSuccessful = response.isSuccessful();
        this.url = response.request().url().toString();
        this.method = response.request().method();
    }

    /**
     * Constructor for creating ApiResponse with individual parameters
     * @param statusCode HTTP status code
     * @param body response body
     * @param headers response headers (can be null)
     * @param responseTime response time in milliseconds
     * @param url request URL
     * @param method HTTP method
     */
    public ApiResponse(int statusCode, String body, Map<String, java.util.List<String>> headers, 
                      long responseTime, String url, String method) {
        this.statusCode = statusCode;
        this.body = body != null ? body : "";
        this.headers = headers != null ? Headers.of(flattenHeaders(headers)) : new Headers.Builder().build();
        this.responseTime = responseTime;
        this.isSuccessful = statusCode >= 200 && statusCode < 300;
        this.url = url != null ? url : "";
        this.method = method != null ? method : "";
    }

    /**
     * Helper method to flatten headers map for OkHttp Headers
     */
    private static Map<String, String> flattenHeaders(Map<String, java.util.List<String>> headers) {
        Map<String, String> flattened = new java.util.HashMap<>();
        if (headers != null) {
            for (Map.Entry<String, java.util.List<String>> entry : headers.entrySet()) {
                java.util.List<String> values = entry.getValue();
                if (values != null && !values.isEmpty()) {
                    flattened.put(entry.getKey(), values.get(0));
                }
            }
        }
        return flattened;
    }

    /**
     * Get HTTP status code
     * @return status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Get response body as string
     * @return response body
     */
    public String getBody() {
        return body;
    }

    /**
     * Get response headers
     * @return headers
     */
    public Headers getHeaders() {
        return headers;
    }

    /**
     * Get specific header value
     * @param name header name
     * @return header value or null if not found
     */
    public String getHeader(String name) {
        return headers.get(name);
    }

    /**
     * Get response time in milliseconds
     * @return response time
     */
    public long getResponseTime() {
        return responseTime;
    }

    /**
     * Check if response is successful (2xx status code)
     * @return true if successful
     */
    public boolean isSuccessful() {
        return isSuccessful;
    }

    /**
     * Get request URL
     * @return URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Get HTTP method
     * @return method (GET, POST, etc.)
     */
    public String getMethod() {
        return method;
    }

    /**
     * Check if status code matches expected value
     * @param expectedCode expected status code
     * @return true if matches
     */
    public boolean hasStatusCode(int expectedCode) {
        return this.statusCode == expectedCode;
    }

    /**
     * Check if response body contains specific text
     * @param text text to search for
     * @return true if contains
     */
    public boolean bodyContains(String text) {
        return body != null && body.contains(text);
    }

    /**
     * Check if response time is within acceptable limit
     * @param maxTimeMs maximum acceptable time in milliseconds
     * @return true if within limit
     */
    public boolean isResponseTimeAcceptable(long maxTimeMs) {
        return responseTime <= maxTimeMs;
    }

    /**
     * Alias for isSuccessful() method
     * @return true if successful
     */
    public boolean isSuccess() {
        return isSuccessful;
    }

    /**
     * Check if response has body content
     * @return true if has body
     */
    public boolean hasBody() {
        return body != null && !body.isEmpty();
    }

    @Override
    public String toString() {
        return String.format("ApiResponse{method='%s', url='%s', statusCode=%d, responseTime=%dms, successful=%s}",
                method, url, statusCode, responseTime, isSuccessful);
    }
}