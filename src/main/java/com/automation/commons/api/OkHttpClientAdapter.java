package com.automation.commons.api;

import okhttp3.*;
import okhttp3.logging.HttpLoggingInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * OkHttp implementation of HttpClient interface
 * Provides HTTP client functionality using OkHttp library
 */
public class OkHttpClientAdapter implements HttpClient {
    private static final Logger logger = LoggerFactory.getLogger(OkHttpClientAdapter.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final MediaType XML = MediaType.get("application/xml; charset=utf-8");
    
    private OkHttpClient client;
    private long connectTimeoutMs = 5000;
    private long readTimeoutMs = 10000;
    private long writeTimeoutMs = 10000;
    
    /**
     * Constructor with default configuration
     */
    public OkHttpClientAdapter() {
        this.client = createHttpClient();
    }
    
    /**
     * Constructor with custom OkHttpClient
     * @param client custom OkHttpClient instance
     */
    public OkHttpClientAdapter(OkHttpClient client) {
        this.client = client;
    }
    
    /**
     * Create OkHttp client with configuration
     * @return configured OkHttpClient
     */
    private OkHttpClient createHttpClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(connectTimeoutMs, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeoutMs, TimeUnit.MILLISECONDS)
                .writeTimeout(writeTimeoutMs, TimeUnit.MILLISECONDS)
                .retryOnConnectionFailure(true);
        
        // Add logging interceptor if debug is enabled
        if (logger.isDebugEnabled()) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(logger::debug);
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(loggingInterceptor);
        }
        
        return builder.build();
    }
    
    @Override
    public HttpResponse execute(HttpRequest httpRequest) {
        Request okHttpRequest = convertToOkHttpRequest(httpRequest);
        return executeOkHttpRequest(okHttpRequest);
    }
    
    @Override
    public ApiResponse get(String url, Map<String, String> headers, Map<String, String> queryParams) {
        String finalUrl = buildUrlWithQueryParams(url, queryParams);
        Request request = buildRequest(finalUrl, "GET", null, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse post(String url, Map<String, String> headers, String jsonBody) {
        RequestBody body = jsonBody != null ? RequestBody.create(jsonBody, JSON) : RequestBody.create("", null);
        Request request = buildRequest(url, "POST", body, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse postForm(String url, Map<String, String> headers, Map<String, String> formData) {
        FormBody.Builder formBuilder = new FormBody.Builder();
        if (formData != null) {
            formData.forEach(formBuilder::add);
        }
        RequestBody body = formBuilder.build();
        Request request = buildRequest(url, "POST", body, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse put(String url, Map<String, String> headers, String jsonBody) {
        RequestBody body = jsonBody != null ? RequestBody.create(jsonBody, JSON) : RequestBody.create("", null);
        Request request = buildRequest(url, "PUT", body, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse patch(String url, Map<String, String> headers, String jsonBody) {
        RequestBody body = jsonBody != null ? RequestBody.create(jsonBody, JSON) : RequestBody.create("", null);
        Request request = buildRequest(url, "PATCH", body, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse delete(String url, Map<String, String> headers) {
        Request request = buildRequest(url, "DELETE", null, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse deleteWithBody(String url, Map<String, String> headers, String jsonBody) {
        RequestBody body = jsonBody != null ? RequestBody.create(jsonBody, JSON) : null;
        Request request = buildRequest(url, "DELETE", body, headers);
        return executeRequest(request);
    }
    
    @Override
    public ApiResponse requestWithXml(String method, String url, Map<String, String> headers, String xmlBody) {
        RequestBody body = xmlBody != null ? RequestBody.create(xmlBody, XML) : null;
        Request request = buildRequest(url, method.toUpperCase(), body, headers);
        return executeRequest(request);
    }
    
    @Override
    public void setConnectTimeout(long timeoutMs) {
        this.connectTimeoutMs = timeoutMs;
        this.client = createHttpClient(); // Recreate client with new timeout
    }
    
    @Override
    public void setReadTimeout(long timeoutMs) {
        this.readTimeoutMs = timeoutMs;
        this.client = createHttpClient(); // Recreate client with new timeout
    }
    
    @Override
    public void setWriteTimeout(long timeoutMs) {
        this.writeTimeoutMs = timeoutMs;
        this.client = createHttpClient(); // Recreate client with new timeout
    }
    
    @Override
    public void close() {
        if (client != null) {
            client.dispatcher().executorService().shutdown();
            client.connectionPool().evictAll();
        }
    }
    
    /**
     * Build URL with query parameters
     * @param baseUrl base URL
     * @param queryParams query parameters
     * @return URL with query parameters
     */
    private String buildUrlWithQueryParams(String baseUrl, Map<String, String> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return baseUrl;
        }
        
        HttpUrl.Builder urlBuilder = HttpUrl.parse(baseUrl).newBuilder();
        queryParams.forEach(urlBuilder::addQueryParameter);
        return urlBuilder.build().toString();
    }
    
    /**
     * Build HTTP request
     * @param url request URL
     * @param method HTTP method
     * @param body request body (can be null)
     * @param headers request headers
     * @return built request
     */
    private Request buildRequest(String url, String method, RequestBody body, Map<String, String> headers) {
        Request.Builder requestBuilder = new Request.Builder().url(url);
        
        // Add headers
        if (headers != null) {
            headers.forEach(requestBuilder::addHeader);
        }
        
        // Set HTTP method and body
        switch (method.toUpperCase()) {
            case "GET":
                requestBuilder.get();
                break;
            case "POST":
                requestBuilder.post(body != null ? body : RequestBody.create("", null));
                break;
            case "PUT":
                requestBuilder.put(body != null ? body : RequestBody.create("", null));
                break;
            case "PATCH":
                requestBuilder.patch(body != null ? body : RequestBody.create("", null));
                break;
            case "DELETE":
                if (body != null) {
                    requestBuilder.delete(body);
                } else {
                    requestBuilder.delete();
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
        
        return requestBuilder.build();
    }
    
    /**
     * Convert HttpRequest to OkHttp Request
     * @param httpRequest HTTP request
     * @return OkHttp Request
     */
    private Request convertToOkHttpRequest(HttpRequest httpRequest) {
        Request.Builder requestBuilder = new Request.Builder().url(httpRequest.getUrl());
        
        // Add headers
        if (httpRequest.getHeaders() != null) {
            httpRequest.getHeaders().forEach(requestBuilder::addHeader);
        }
        
        // Set HTTP method and body
        RequestBody body = null;
        if (httpRequest.isFormRequest() && httpRequest.getFormData() != null) {
            FormBody.Builder formBuilder = new FormBody.Builder();
            httpRequest.getFormData().forEach(formBuilder::add);
            body = formBuilder.build();
        } else if (httpRequest.getBody() != null && !httpRequest.getBody().isEmpty()) {
            String contentType = httpRequest.getHeader("Content-Type");
            MediaType mediaType = contentType != null ? MediaType.parse(contentType) : JSON;
            body = RequestBody.create(httpRequest.getBody(), mediaType);
        }
        
        switch (httpRequest.getMethod().toUpperCase()) {
            case "GET":
                requestBuilder.get();
                break;
            case "POST":
                requestBuilder.post(body != null ? body : RequestBody.create("", null));
                break;
            case "PUT":
                requestBuilder.put(body != null ? body : RequestBody.create("", null));
                break;
            case "PATCH":
                requestBuilder.patch(body != null ? body : RequestBody.create("", null));
                break;
            case "DELETE":
                if (body != null) {
                    requestBuilder.delete(body);
                } else {
                    requestBuilder.delete();
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + httpRequest.getMethod());
        }
        
        return requestBuilder.build();
    }
    
    /**
     * Execute OkHttp request and return HttpResponse
     * @param request OkHttp request
     * @return HttpResponse
     */
    private HttpResponse executeOkHttpRequest(Request request) {
        try {
            logger.debug("Executing {} request to: {}", request.method(), request.url());
            
            Response response = client.newCall(request).execute();
            
            String responseBody = "";
            if (response.body() != null) {
                responseBody = response.body().string();
            }
            
            HttpResponse httpResponse = new HttpResponse(
                    response.code(),
                    responseBody,
                    response.headers().toMultimap(),
                    response.message()
            );
            
            logger.debug("Response received: {} {} ", response.code(), response.message());
            
            response.close();
            return httpResponse;
            
        } catch (IOException e) {
            logger.error("Request failed: {} {}", request.method(), request.url(), e);
            
            // Return error response
            return new HttpResponse(
                    -1, // Error code
                    "Request failed: " + e.getMessage(),
                    null,
                    "Request Failed"
            );
        }
    }
    
    /**
     * Execute HTTP request and return API response
     * @param request HTTP request
     * @return API response
     */
    private ApiResponse executeRequest(Request request) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing {} request to: {}", request.method(), request.url());
            
            Response response = client.newCall(request).execute();
            long responseTime = System.currentTimeMillis() - startTime;
            
            String responseBody = "";
            if (response.body() != null) {
                responseBody = response.body().string();
            }
            
            ApiResponse apiResponse = new ApiResponse(
                    response.code(),
                    responseBody,
                    response.headers().toMultimap(),
                    responseTime,
                    request.url().toString(),
                    request.method()
            );
            
            logger.debug("Response received: {} {} in {}ms", 
                    response.code(), response.message(), responseTime);
            
            response.close();
            return apiResponse;
            
        } catch (IOException e) {
            long responseTime = System.currentTimeMillis() - startTime;
            logger.error("Request failed: {} {}", request.method(), request.url(), e);
            
            // Return error response
            return new ApiResponse(
                    -1, // Error code
                    "Request failed: " + e.getMessage(),
                    null,
                    responseTime,
                    request.url().toString(),
                    request.method()
            );
        }
    }
    
    /**
     * Get the underlying OkHttpClient instance
     * @return OkHttpClient instance
     */
    public OkHttpClient getOkHttpClient() {
        return client;
    }
}