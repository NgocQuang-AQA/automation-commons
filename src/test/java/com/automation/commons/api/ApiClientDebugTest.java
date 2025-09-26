package com.automation.commons.api;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class ApiClientDebugTest {
    private static final Logger logger = LoggerFactory.getLogger(ApiClientDebugTest.class);
    
    @Test
    public void testApiClientWithBestAvailableClient() {
        try {
            logger.info("Creating HttpClient using createBestAvailableClient...");
            HttpClient client = HttpClientFactory.createBestAvailableClient();
            logger.info("HttpClient created: {}", client.getClass().getName());
            
            logger.info("Creating ApiClient...");
            ApiClient apiClient = new ApiClient(client);
            logger.info("ApiClient created successfully");
            
            // Add custom headers
            Map<String, String> headers = new HashMap<>();
            headers.put("User-Agent", "Automation-Commons-Test/1.0");
            headers.put("Accept", "application/json");
            headers.put("X-Custom-Header", "test-value");
            
            logger.info("Making GET request to httpbin.org...");
            ApiResponse response = apiClient.get("https://httpbin.org/headers", null, headers);
            
            logger.info("Response received - Status: {}", response.getStatusCode());
            logger.info("Response body: {}", response.getBody());
            
            System.out.println("ApiClient test - Status: " + response.getStatusCode());
            System.out.println("ApiClient test - Body: " + response.getBody());
            
        } catch (Exception e) {
            logger.error("Exception in ApiClient test", e);
            System.out.println("Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}