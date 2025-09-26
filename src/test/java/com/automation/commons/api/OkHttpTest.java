package com.automation.commons.api;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class OkHttpTest {
    private static final Logger logger = LoggerFactory.getLogger(OkHttpTest.class);
    
    @Test
    public void testOkHttpDirectly() {
        try {
            OkHttpClientAdapter adapter = new OkHttpClientAdapter();
            
            Map<String, String> headers = new HashMap<>();
            headers.put("User-Agent", "Test-Agent/1.0");
            
            logger.info("Testing OkHttp adapter directly...");
            ApiResponse response = adapter.get("https://httpbin.org/headers", null, headers);
            
            logger.info("Response status: {}", response.getStatusCode());
            logger.info("Response body: {}", response.getBody());
            
            System.out.println("Direct OkHttp test - Status: " + response.getStatusCode());
            System.out.println("Direct OkHttp test - Body: " + response.getBody());
            
        } catch (Exception e) {
            logger.error("Exception in direct OkHttp test", e);
            System.out.println("Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}