package com.automation.commons.api;

import java.util.Map;

/**
 * HTTP request wrapper class
 * Provides a common interface for HTTP requests across different implementations
 */
public class HttpRequest {
    private final String url;
    private final String method;
    private final String body;
    private final Map<String, String> headers;
    private final Map<String, String> formData;
    private final boolean isFormRequest;
    
    /**
     * Constructor for JSON/XML requests
     * @param url request URL
     * @param method HTTP method
     * @param body request body (JSON/XML)
     * @param headers request headers
     */
    public HttpRequest(String url, String method, String body, Map<String, String> headers) {
        this.url = url;
        this.method = method;
        this.body = body;
        this.headers = headers;
        this.formData = null;
        this.isFormRequest = false;
    }
    
    /**
     * Constructor for form data requests
     * @param url request URL
     * @param method HTTP method
     * @param formData form data
     * @param headers request headers
     */
    public HttpRequest(String url, String method, Map<String, String> formData, Map<String, String> headers) {
        this.url = url;
        this.method = method;
        this.body = null;
        this.headers = headers;
        this.formData = formData;
        this.isFormRequest = true;
    }
    
    /**
     * Get request URL
     * @return request URL
     */
    public String getUrl() {
        return url;
    }
    
    /**
     * Get HTTP method
     * @return HTTP method
     */
    public String getMethod() {
        return method;
    }
    
    /**
     * Get request body
     * @return request body (can be null)
     */
    public String getBody() {
        return body;
    }
    
    /**
     * Get request headers
     * @return request headers
     */
    public Map<String, String> getHeaders() {
        return headers;
    }
    
    /**
     * Get form data
     * @return form data (can be null)
     */
    public Map<String, String> getFormData() {
        return formData;
    }
    
    /**
     * Check if this is a form request
     * @return true if form request, false otherwise
     */
    public boolean isFormRequest() {
        return isFormRequest;
    }
    
    /**
     * Get header value by name
     * @param name header name
     * @return header value or null if not found
     */
    public String getHeader(String name) {
        return headers != null ? headers.get(name) : null;
    }
    
    /**
     * Check if request has body
     * @return true if has body, false otherwise
     */
    public boolean hasBody() {
        return (body != null && !body.isEmpty()) || (formData != null && !formData.isEmpty());
    }
    
    @Override
    public String toString() {
        return String.format("HttpRequest{method='%s', url='%s', hasBody=%s, isFormRequest=%s}", 
                method, url, hasBody(), isFormRequest);
    }
}