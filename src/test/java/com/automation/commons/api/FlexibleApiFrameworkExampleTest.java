package com.automation.commons.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Example test demonstrating the flexible API framework
 * that can work with different HTTP client implementations
 * including OkHttp, Rest Assured, and custom implementations
 */
public class FlexibleApiFrameworkExampleTest {
    
    private static final Logger logger = LoggerFactory.getLogger(FlexibleApiFrameworkExampleTest.class);
    
    @BeforeEach
    void setUp() {
        logger.info("Setting up flexible API framework tests");
    }
    
    @Test
    void testWithOkHttpClient() {
        logger.info("Testing with OkHttp client implementation");
        
        // Create OkHttp-based client
        HttpClient okHttpClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.OKHTTP);
        ApiClient apiClient = new ApiClient(okHttpClient);
        
        // Test basic GET request
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/posts/1");
        
        logger.info("OkHttp Response Status: {}", response.getStatusCode());
        logger.info("OkHttp Response Time: {}ms", response.getResponseTime());
        
        assert response.isSuccess();
        assert response.hasBody();
    }
    
    @Test
    void testWithRestAssuredClient() {
        logger.info("Testing with Rest Assured client implementation");
        
        // Check if Rest Assured is available
        if (!HttpClientFactory.isClientTypeAvailable(HttpClientFactory.ClientType.REST_ASSURED)) {
            logger.warn("Rest Assured not available, skipping test");
            return;
        }
        
        // Create Rest Assured-based client
        HttpClient restAssuredClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.REST_ASSURED);
        ApiClient apiClient = new ApiClient(restAssuredClient);
        
        // Test basic GET request
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/posts/1");
        
        logger.info("Rest Assured Response Status: {}", response.getStatusCode());
        logger.info("Rest Assured Response Time: {}ms", response.getResponseTime());
        
        assert response.isSuccess();
        assert response.hasBody();
    }
    
    @Test
    void testAutoDetectBestClient() {
        logger.info("Testing auto-detection of best available client");
        
        // Let the factory choose the best available client
        HttpClient autoClient = HttpClientFactory.createBestAvailableClient();
        ApiClient apiClient = new ApiClient(autoClient);
        
        // Test POST request with JSON body
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        
        String jsonBody = "{\"title\": \"Test Post\", \"body\": \"Test content\", \"userId\": 1}";
        
        ApiResponse response = apiClient.post("https://jsonplaceholder.typicode.com/posts", jsonBody, headers);
        
        logger.info("Auto-detected client Response Status: {}", response.getStatusCode());
        logger.info("Auto-detected client Response Time: {}ms", response.getResponseTime());
        
        assert response.getStatusCode() == 201; // Created
        assert response.hasBody();
    }
    
    @Test
    void testClientSwitching() {
        logger.info("Testing switching between different client implementations");
        
        // Test with OkHttp
        HttpClient okHttpClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.OKHTTP);
        ApiClient apiClient1 = new ApiClient(okHttpClient);
        
        ApiResponse response1 = apiClient1.get("https://jsonplaceholder.typicode.com/users/1");
        logger.info("OkHttp client response: {}", response1.getStatusCode());
        
        // Switch to Rest Assured if available
        if (HttpClientFactory.isClientTypeAvailable(HttpClientFactory.ClientType.REST_ASSURED)) {
            HttpClient restAssuredClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.REST_ASSURED);
            ApiClient apiClient2 = new ApiClient(restAssuredClient);
            
            ApiResponse response2 = apiClient2.get("https://jsonplaceholder.typicode.com/users/1");
            logger.info("Rest Assured client response: {}", response2.getStatusCode());
            
            // Both should return the same data
            assert response1.getStatusCode() == response2.getStatusCode();
        }
    }
    
    @Test
    void testWithCustomHeaders() {
        logger.info("Testing custom headers with flexible framework");
        
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        ApiClient apiClient = new ApiClient(client);
        
        // Add custom headers
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", "Automation-Commons-Test/1.0");
        headers.put("Accept", "application/json");
        headers.put("X-Custom-Header", "test-value");
        
        ApiResponse response = apiClient.get("https://httpbin.org/headers", null, headers);
        
        logger.info("Custom headers response: {}", response.getStatusCode());
        logger.info("Response body: {}", response.getBody());
        
        System.out.println("Response status: " + response.getStatusCode());
        System.out.println("Response body: " + response.getBody());
        
        assert response.isSuccess() : "Response was not successful. Status: " + response.getStatusCode();
        assert response.getBody().contains("User-Agent") : "Response body does not contain User-Agent. Body: " + response.getBody();
        assert response.getBody().contains("Automation-Commons-Test/1.0") : "Response body does not contain Automation-Commons-Test/1.0. Body: " + response.getBody();
    }
    
    @Test
    void testFormDataSubmission() {
        logger.info("Testing form data submission with flexible framework");
        
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        ApiClient apiClient = new ApiClient(client);
        
        // Prepare form data
        Map<String, String> formData = new HashMap<>();
        formData.put("name", "John Doe");
        formData.put("email", "john.doe@example.com");
        formData.put("message", "Test message from automation framework");
        
        ApiResponse response = apiClient.postForm("https://httpbin.org/post", null, formData);
        
        logger.info("Form submission response: {}", response.getStatusCode());
        logger.info("Response time: {}ms", response.getResponseTime());
        
        assert response.isSuccess();
        assert response.hasBody();
        assert response.getBody().contains("John Doe");
    }
    
    @Test
    void testPerformanceAnalysis() {
        logger.info("Testing performance analysis with flexible framework");
        
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        ApiClient apiClient = new ApiClient(client);
        
        // Make multiple requests to analyze performance
        long totalTime = 0;
        int requestCount = 5;
        
        for (int i = 0; i < requestCount; i++) {
            ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/posts/" + (i + 1));
            totalTime += response.getResponseTime();
            
            logger.info("Request {} - Status: {}, Time: {}ms", 
                    i + 1, response.getStatusCode(), response.getResponseTime());
            
            // Check performance
            ResponseTimeChecker.PerformanceCategory category = 
                    ResponseTimeChecker.getPerformanceCategory(response.getResponseTime());
            logger.info("Performance category: {}", category);
            
            assert response.isSuccess();
        }
        
        double averageTime = (double) totalTime / requestCount;
        logger.info("Average response time: {}ms", averageTime);
        
        // Verify reasonable performance
        assert averageTime < 5000; // Should be less than 5 seconds on average
    }
    
    @Test
    void testErrorHandling() {
        logger.info("Testing error handling with flexible framework");
        
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        ApiClient apiClient = new ApiClient(client);
        
        // Test 404 error
        ApiResponse response404 = apiClient.get("https://jsonplaceholder.typicode.com/posts/999999");
        logger.info("404 Response Status: {}", response404.getStatusCode());
        assert response404.getStatusCode() == 404;
        assert !response404.isSuccess();
        
        // Test invalid URL (should handle gracefully)
        ApiResponse responseInvalid = apiClient.get("https://this-domain-absolutely-does-not-exist-12345.invalid");
        logger.info("Invalid URL Response Status: {}", responseInvalid.getStatusCode());
        assert !responseInvalid.isSuccess();
    }
    
    @Test
    void testClientAvailabilityCheck() {
        logger.info("Testing client availability checks");
        
        // Check OkHttp availability (should always be true)
        boolean okHttpAvailable = HttpClientFactory.isClientTypeAvailable(HttpClientFactory.ClientType.OKHTTP);
        logger.info("OkHttp available: {}", okHttpAvailable);
        assert okHttpAvailable; // OkHttp should always be available
        
        // Check Rest Assured availability
        boolean restAssuredAvailable = HttpClientFactory.isClientTypeAvailable(HttpClientFactory.ClientType.REST_ASSURED);
        logger.info("Rest Assured available: {}", restAssuredAvailable);
        
        // Get available clients info
        String availableClients = HttpClientFactory.getAvailableClientsInfo();
        logger.info("Available clients: {}", availableClients);
        
        assert availableClients.contains("OKHTTP: Available");
    }
}