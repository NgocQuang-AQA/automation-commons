package com.automation.commons.api;

import java.util.List;
import java.util.Map;

/**
 * HTTP response wrapper class
 * Provides a common interface for HTTP responses across different implementations
 */
public class HttpResponse {
    private final int statusCode;
    private final String body;
    private final Map<String, List<String>> headers;
    private final String reasonPhrase;
    
    /**
     * Constructor with all response data
     * @param statusCode HTTP status code
     * @param body response body
     * @param headers response headers
     * @param reasonPhrase HTTP reason phrase (optional)
     */
    public HttpResponse(int statusCode, String body, Map<String, List<String>> headers, String reasonPhrase) {
        this.statusCode = statusCode;
        this.body = body != null ? body : "";
        this.headers = headers;
        this.reasonPhrase = reasonPhrase;
    }
    
    /**
     * Constructor without reason phrase
     * @param statusCode HTTP status code
     * @param body response body
     * @param headers response headers
     */
    public HttpResponse(int statusCode, String body, Map<String, List<String>> headers) {
        this(statusCode, body, headers, null);
    }
    
    /**
     * Get HTTP status code
     * @return status code
     */
    public int getStatusCode() {
        return statusCode;
    }
    
    /**
     * Get response body
     * @return response body
     */
    public String getBody() {
        return body;
    }
    
    /**
     * Get response headers
     * @return response headers
     */
    public Map<String, List<String>> getHeaders() {
        return headers;
    }
    
    /**
     * Get HTTP reason phrase
     * @return reason phrase (can be null)
     */
    public String getReasonPhrase() {
        return reasonPhrase;
    }
    
    /**
     * Get header value by name (returns first value if multiple)
     * @param name header name (case-insensitive)
     * @return header value or null if not found
     */
    public String getHeader(String name) {
        if (headers == null) {
            return null;
        }
        
        // Case-insensitive header lookup
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                List<String> values = entry.getValue();
                return values != null && !values.isEmpty() ? values.get(0) : null;
            }
        }
        
        return null;
    }
    
    /**
     * Get all header values by name
     * @param name header name (case-insensitive)
     * @return list of header values or null if not found
     */
    public List<String> getHeaders(String name) {
        if (headers == null) {
            return null;
        }
        
        // Case-insensitive header lookup
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                return entry.getValue();
            }
        }
        
        return null;
    }
    
    /**
     * Check if response is successful (status code 2xx)
     * @return true if successful, false otherwise
     */
    public boolean isSuccessful() {
        return statusCode >= 200 && statusCode < 300;
    }
    
    /**
     * Check if response is client error (status code 4xx)
     * @return true if client error, false otherwise
     */
    public boolean isClientError() {
        return statusCode >= 400 && statusCode < 500;
    }
    
    /**
     * Check if response is server error (status code 5xx)
     * @return true if server error, false otherwise
     */
    public boolean isServerError() {
        return statusCode >= 500 && statusCode < 600;
    }
    
    /**
     * Check if response has body
     * @return true if has body, false otherwise
     */
    public boolean hasBody() {
        return body != null && !body.isEmpty();
    }
    
    /**
     * Get content type from headers
     * @return content type or null if not found
     */
    public String getContentType() {
        return getHeader("Content-Type");
    }
    
    /**
     * Get content length from headers
     * @return content length or -1 if not found or invalid
     */
    public long getContentLength() {
        String contentLength = getHeader("Content-Length");
        if (contentLength != null) {
            try {
                return Long.parseLong(contentLength);
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }
    
    @Override
    public String toString() {
        return String.format("HttpResponse{statusCode=%d, reasonPhrase='%s', hasBody=%s, contentType='%s'}", 
                statusCode, reasonPhrase, hasBody(), getContentType());
    }
}