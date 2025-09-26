package com.automation.commons.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Factory class for creating HTTP client instances
 * Supports multiple implementations: OkHttp, Rest Assured, and custom implementations
 */
public class HttpClientFactory {
    private static final Logger logger = LoggerFactory.getLogger(HttpClientFactory.class);
    
    /**
     * Supported HTTP client types
     */
    public enum ClientType {
        OKHTTP,
        REST_ASSURED,
        CUSTOM
    }
    
    /**
     * Create HTTP client with default type (OkHttp)
     * @return HttpClient instance
     */
    public static HttpClient createClient() {
        return createClient(ClientType.OKHTTP);
    }
    
    /**
     * Create HTTP client with specified type
     * @param clientType type of HTTP client to create
     * @return HttpClient instance
     */
    public static HttpClient createClient(ClientType clientType) {
        switch (clientType) {
            case OKHTTP:
                logger.debug("Creating OkHttp client");
                return new OkHttpClientAdapter();
                
            case REST_ASSURED:
                logger.debug("Creating Rest Assured client");
                try {
                    // Check if Rest Assured is available in classpath
                    Class.forName("io.restassured.RestAssured");
                    return new RestAssuredClientAdapter();
                } catch (ClassNotFoundException e) {
                    logger.warn("Rest Assured not found in classpath, falling back to OkHttp");
                    return new OkHttpClientAdapter();
                }
                
            case CUSTOM:
                logger.debug("Custom client type specified, returning OkHttp as default");
                return new OkHttpClientAdapter();
                
            default:
                logger.warn("Unknown client type: {}, using OkHttp as default", clientType);
                return new OkHttpClientAdapter();
        }
    }
    
    /**
     * Create HTTP client with custom implementation
     * @param customClient custom HttpClient implementation
     * @return HttpClient instance
     */
    public static HttpClient createClient(HttpClient customClient) {
        if (customClient == null) {
            logger.warn("Custom client is null, using OkHttp as default");
            return new OkHttpClientAdapter();
        }
        
        logger.debug("Using custom HTTP client: {}", customClient.getClass().getSimpleName());
        return customClient;
    }
    
    /**
     * Create OkHttp client with custom OkHttpClient instance
     * @param okHttpClient custom OkHttpClient instance
     * @return HttpClient instance
     */
    public static HttpClient createOkHttpClient(okhttp3.OkHttpClient okHttpClient) {
        logger.debug("Creating OkHttp client with custom OkHttpClient instance");
        return new OkHttpClientAdapter(okHttpClient);
    }
    
    /**
     * Auto-detect and create the best available HTTP client
     * Priority: Rest Assured > OkHttp
     * @return HttpClient instance
     */
    public static HttpClient createBestAvailableClient() {
        // Try Rest Assured first
        try {
            Class.forName("io.restassured.RestAssured");
            logger.debug("Rest Assured detected, using RestAssuredClientAdapter");
            return new RestAssuredClientAdapter();
        } catch (ClassNotFoundException e) {
            logger.debug("Rest Assured not available, checking OkHttp");
        }
        
        // Try OkHttp
        try {
            Class.forName("okhttp3.OkHttpClient");
            logger.debug("OkHttp detected, using OkHttpClientAdapter");
            return new OkHttpClientAdapter();
        } catch (ClassNotFoundException e) {
            logger.error("No supported HTTP client found in classpath");
            throw new RuntimeException("No supported HTTP client library found. Please add OkHttp or Rest Assured to your dependencies.");
        }
    }
    
    /**
     * Check if a specific HTTP client type is available
     * @param clientType client type to check
     * @return true if available, false otherwise
     */
    public static boolean isClientTypeAvailable(ClientType clientType) {
        switch (clientType) {
            case OKHTTP:
                try {
                    Class.forName("okhttp3.OkHttpClient");
                    return true;
                } catch (ClassNotFoundException e) {
                    return false;
                }
                
            case REST_ASSURED:
                try {
                    Class.forName("io.restassured.RestAssured");
                    return true;
                } catch (ClassNotFoundException e) {
                    return false;
                }
                
            case CUSTOM:
                return true; // Custom implementations are always "available"
                
            default:
                return false;
        }
    }
    
    /**
     * Get information about available HTTP client types
     * @return string with availability information
     */
    public static String getAvailableClientsInfo() {
        StringBuilder info = new StringBuilder("Available HTTP clients:\n");
        
        for (ClientType type : ClientType.values()) {
            boolean available = isClientTypeAvailable(type);
            info.append(String.format("- %s: %s\n", type, available ? "Available" : "Not Available"));
        }
        
        return info.toString();
    }
}