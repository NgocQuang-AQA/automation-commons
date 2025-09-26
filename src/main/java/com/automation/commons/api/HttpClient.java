package com.automation.commons.api;

import java.util.Map;

/**
 * Abstract HTTP client interface for different implementations
 * Supports integration with various frameworks like Rest Assured, Serenity BDD, etc.
 */
public interface HttpClient {
    
    /**
     * Execute HTTP request
     * @param request HTTP request object
     * @return HTTP response
     */
    HttpResponse execute(HttpRequest request);
    
    /**
     * Execute GET request
     * @param url request URL
     * @param headers request headers
     * @param queryParams query parameters
     * @return API response
     */
    ApiResponse get(String url, Map<String, String> headers, Map<String, String> queryParams);
    
    /**
     * Execute POST request with JSON body
     * @param url request URL
     * @param headers request headers
     * @param jsonBody JSON request body
     * @return API response
     */
    ApiResponse post(String url, Map<String, String> headers, String jsonBody);
    
    /**
     * Execute POST request with form data
     * @param url request URL
     * @param headers request headers
     * @param formData form data
     * @return API response
     */
    ApiResponse postForm(String url, Map<String, String> headers, Map<String, String> formData);
    
    /**
     * Execute PUT request
     * @param url request URL
     * @param headers request headers
     * @param jsonBody JSON request body
     * @return API response
     */
    ApiResponse put(String url, Map<String, String> headers, String jsonBody);
    
    /**
     * Execute PATCH request
     * @param url request URL
     * @param headers request headers
     * @param jsonBody JSON request body
     * @return API response
     */
    ApiResponse patch(String url, Map<String, String> headers, String jsonBody);
    
    /**
     * Execute DELETE request
     * @param url request URL
     * @param headers request headers
     * @return API response
     */
    ApiResponse delete(String url, Map<String, String> headers);
    
    /**
     * Execute DELETE request with body
     * @param url request URL
     * @param headers request headers
     * @param jsonBody JSON request body
     * @return API response
     */
    ApiResponse deleteWithBody(String url, Map<String, String> headers, String jsonBody);
    
    /**
     * Execute custom request with XML body
     * @param method HTTP method
     * @param url request URL
     * @param headers request headers
     * @param xmlBody XML request body
     * @return API response
     */
    ApiResponse requestWithXml(String method, String url, Map<String, String> headers, String xmlBody);
    
    /**
     * Set connection timeout
     * @param timeoutMs timeout in milliseconds
     */
    void setConnectTimeout(long timeoutMs);
    
    /**
     * Set read timeout
     * @param timeoutMs timeout in milliseconds
     */
    void setReadTimeout(long timeoutMs);
    
    /**
     * Set write timeout
     * @param timeoutMs timeout in milliseconds
     */
    void setWriteTimeout(long timeoutMs);
    
    /**
     * Close the HTTP client and release resources
     */
    void close();
}