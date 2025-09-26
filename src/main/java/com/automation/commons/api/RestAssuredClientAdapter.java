package com.automation.commons.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Rest Assured implementation of HttpClient interface
 * Provides HTTP client functionality using Rest Assured library
 * Note: Requires rest-assured dependency to be added to your project
 */
public class RestAssuredClientAdapter implements HttpClient {
    private static final Logger logger = LoggerFactory.getLogger(RestAssuredClientAdapter.class);
    
    private long connectTimeoutMs = 5000;
    private long readTimeoutMs = 10000;
    private long writeTimeoutMs = 10000;
    
    /**
     * Constructor with default configuration
     */
    public RestAssuredClientAdapter() {
        configureRestAssured();
    }
    
    /**
     * Configure Rest Assured with default settings
     */
    private void configureRestAssured() {
        RestAssured.config = RestAssured.config()
                .httpClient(RestAssured.config().getHttpClientConfig()
                        .setParam("http.connection.timeout", (int) connectTimeoutMs)
                        .setParam("http.socket.timeout", (int) readTimeoutMs));
        
        // Enable logging if debug is enabled
        if (logger.isDebugEnabled()) {
            RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        }
    }
    
    @Override
    public HttpResponse execute(HttpRequest httpRequest) {
        try {
            logger.debug("Executing {} request to: {}", httpRequest.getMethod(), httpRequest.getUrl());
            
            RequestSpecification request = RestAssured.given();
            
            // Add headers
            if (httpRequest.getHeaders() != null && !httpRequest.getHeaders().isEmpty()) {
                request.headers(httpRequest.getHeaders());
            }
            
            // Add body based on request type
            if (httpRequest.isFormRequest() && httpRequest.getFormData() != null) {
                request.contentType("application/x-www-form-urlencoded")
                       .formParams(httpRequest.getFormData());
            } else if (httpRequest.getBody() != null && !httpRequest.getBody().isEmpty()) {
                String contentType = httpRequest.getHeader("Content-Type");
                if (contentType != null) {
                    request.contentType(contentType);
                }
                request.body(httpRequest.getBody());
            }
            
            Response response = executeRestAssuredRequest(request, httpRequest.getMethod(), httpRequest.getUrl());
            return convertToHttpResponse(response);
            
        } catch (Exception e) {
            logger.error("{} request failed: {}", httpRequest.getMethod(), httpRequest.getUrl(), e);
            return createErrorHttpResponse(e);
        }
    }
    
    @Override
    public ApiResponse get(String url, Map<String, String> headers, Map<String, String> queryParams) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing GET request to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (queryParams != null && !queryParams.isEmpty()) {
                request.queryParams(queryParams);
            }
            
            Response response = request.get(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "GET");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("GET request failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "GET");
        }
    }
    
    @Override
    public ApiResponse post(String url, Map<String, String> headers, String jsonBody) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing POST request to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (jsonBody != null && !jsonBody.isEmpty()) {
                request.contentType("application/json")
                       .body(jsonBody);
            }
            
            Response response = request.post(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "POST");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("POST request failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "POST");
        }
    }
    
    @Override
    public ApiResponse postForm(String url, Map<String, String> headers, Map<String, String> formData) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing POST form request to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (formData != null && !formData.isEmpty()) {
                request.contentType("application/x-www-form-urlencoded")
                       .formParams(formData);
            }
            
            Response response = request.post(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "POST");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("POST form request failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "POST");
        }
    }
    
    @Override
    public ApiResponse put(String url, Map<String, String> headers, String jsonBody) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing PUT request to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (jsonBody != null && !jsonBody.isEmpty()) {
                request.contentType("application/json")
                       .body(jsonBody);
            }
            
            Response response = request.put(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "PUT");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("PUT request failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "PUT");
        }
    }
    
    @Override
    public ApiResponse patch(String url, Map<String, String> headers, String jsonBody) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing PATCH request to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (jsonBody != null && !jsonBody.isEmpty()) {
                request.contentType("application/json")
                       .body(jsonBody);
            }
            
            Response response = request.patch(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "PATCH");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("PATCH request failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "PATCH");
        }
    }
    
    @Override
    public ApiResponse delete(String url, Map<String, String> headers) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing DELETE request to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            Response response = request.delete(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "DELETE");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("DELETE request failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "DELETE");
        }
    }
    
    @Override
    public ApiResponse deleteWithBody(String url, Map<String, String> headers, String jsonBody) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing DELETE request with body to: {}", url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (jsonBody != null && !jsonBody.isEmpty()) {
                request.contentType("application/json")
                       .body(jsonBody);
            }
            
            Response response = request.delete(url);
            long responseTime = System.currentTimeMillis() - startTime;
            
            return convertToApiResponse(response, responseTime, url, "DELETE");
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("DELETE request with body failed: {}", url, e);
            return createErrorResponse(e, responseTime, url, "DELETE");
        }
    }
    
    @Override
    public ApiResponse requestWithXml(String method, String url, Map<String, String> headers, String xmlBody) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing {} request with XML to: {}", method, url);
            
            RequestSpecification request = RestAssured.given();
            
            if (headers != null && !headers.isEmpty()) {
                request.headers(headers);
            }
            
            if (xmlBody != null && !xmlBody.isEmpty()) {
                request.contentType("application/xml")
                       .body(xmlBody);
            }
            
            Response response;
            switch (method.toUpperCase()) {
                case "GET":
                    response = request.get(url);
                    break;
                case "POST":
                    response = request.post(url);
                    break;
                case "PUT":
                    response = request.put(url);
                    break;
                case "PATCH":
                    response = request.patch(url);
                    break;
                case "DELETE":
                    response = request.delete(url);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported HTTP method: " + method);
            }
            
            long responseTime = System.currentTimeMillis() - startTime;
            return convertToApiResponse(response, responseTime, url, method);
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("{} request with XML failed: {}", method, url, e);
            return createErrorResponse(e, responseTime, url, method);
        }
    }
    
    @Override
    public void setConnectTimeout(long timeoutMs) {
        this.connectTimeoutMs = timeoutMs;
        configureRestAssured();
    }
    
    @Override
    public void setReadTimeout(long timeoutMs) {
        this.readTimeoutMs = timeoutMs;
        configureRestAssured();
    }
    
    @Override
    public void setWriteTimeout(long timeoutMs) {
        this.writeTimeoutMs = timeoutMs;
        // Rest Assured doesn't have separate write timeout, using read timeout
        configureRestAssured();
    }
    
    @Override
    public void close() {
        // Rest Assured doesn't require explicit cleanup
        logger.debug("RestAssured client closed");
    }
    
    /**
     * Convert Rest Assured Response to ApiResponse
     * @param response Rest Assured response
     * @param responseTime response time in milliseconds
     * @param url request URL
     * @param method HTTP method
     * @return ApiResponse
     */
    private ApiResponse convertToApiResponse(Response response, long responseTime, String url, String method) {
        // Convert Rest Assured headers to Map<String, List<String>>
        Map<String, List<String>> headers = new HashMap<>();
        response.getHeaders().forEach(header -> {
            headers.put(header.getName(), List.of(header.getValue()));
        });
        
        logger.debug("Response received: {} in {}ms", response.getStatusCode(), responseTime);
        
        return new ApiResponse(
                response.getStatusCode(),
                response.getBody().asString(),
                headers,
                responseTime,
                url,
                method
        );
    }
    
    /**
     * Create error response for exceptions
     * @param e exception
     * @param responseTime response time in milliseconds
     * @param url request URL
     * @param method HTTP method
     * @return ApiResponse with error information
     */
    private ApiResponse createErrorResponse(Exception e, long responseTime, String url, String method) {
        return new ApiResponse(
                -1, // Error code
                "Request failed: " + e.getMessage(),
                null,
                responseTime,
                url,
                method
        );
    }
    
    /**
     * Execute Rest Assured request based on HTTP method
     * @param request RequestSpecification
     * @param method HTTP method
     * @param url request URL
     * @return Rest Assured Response
     */
    private Response executeRestAssuredRequest(RequestSpecification request, String method, String url) {
        switch (method.toUpperCase()) {
            case "GET":
                return request.get(url);
            case "POST":
                return request.post(url);
            case "PUT":
                return request.put(url);
            case "PATCH":
                return request.patch(url);
            case "DELETE":
                return request.delete(url);
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
    }
    
    /**
     * Convert Rest Assured Response to HttpResponse
     * @param response Rest Assured response
     * @return HttpResponse
     */
    private HttpResponse convertToHttpResponse(Response response) {
        // Convert Rest Assured headers to Map<String, List<String>>
        Map<String, List<String>> headers = new HashMap<>();
        response.getHeaders().forEach(header -> {
            headers.put(header.getName(), List.of(header.getValue()));
        });
        
        logger.debug("Response received: {}", response.getStatusCode());
        
        return new HttpResponse(
                response.getStatusCode(),
                response.getBody().asString(),
                headers,
                response.getStatusLine()
        );
    }
    
    /**
     * Create error HttpResponse for exceptions
     * @param e exception
     * @return HttpResponse with error information
     */
    private HttpResponse createErrorHttpResponse(Exception e) {
        return new HttpResponse(
                -1, // Error code
                "Request failed: " + e.getMessage(),
                null,
                "Request Failed"
        );
    }
    
    /**
     * Get Rest Assured RequestSpecification for advanced usage
     * @return RequestSpecification
     */
    public RequestSpecification getRequestSpecification() {
        return RestAssured.given();
    }
}