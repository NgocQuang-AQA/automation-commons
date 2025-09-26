package com.automation.commons.api;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * Example test cases demonstrating API functionality usage
 * These tests show how to use the API testing framework components
 */
public class ApiClientExampleTest {
    
    private ApiClient apiClient;
    private ApiConfig config;
    private HeaderManager headerManager;
    
    @BeforeClass
    public void setUp() {
        // Initialize API configuration
        config = new ApiConfig();
        config.setBaseUrl("https://jsonplaceholder.typicode.com");
        config.addEndpoint("posts", "/posts");
        config.addEndpoint("users", "/users");
        config.addEndpoint("comments", "/comments");
        
        // Initialize header manager
        headerManager = new HeaderManager();
        headerManager.addBaseHeader("User-Agent", "AutomationCommons/1.0");
        headerManager.addBaseHeader("Accept", "application/json");
        
        // Create API client with HttpClient and config
        HttpClient httpClient = HttpClientFactory.createBestAvailableClient();
        apiClient = new ApiClient(httpClient, config);
    }
    
    @AfterClass
    public void tearDown() {
        if (apiClient != null) {
            apiClient.close();
        }
    }
    
    @Test
    public void testGetRequest() {
        // Test basic GET request
        ApiResponse response = apiClient.get("/posts/1");
        
        Assert.assertTrue(response.isSuccess(), "GET request should be successful");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertFalse(response.getBody().isEmpty(), "Response body should not be empty");
        Assert.assertTrue(response.getBody().contains("userId"), "Response should contain userId field");
        
        // Check response time
        Assert.assertTrue(ResponseTimeChecker.isResponseTimeAcceptable(response.getResponseTime(), 5000),
                "Response time should be under 5 seconds");
        
        System.out.println("GET Response: " + response.getBody());
        System.out.println("Response Time: " + ResponseTimeChecker.formatResponseTime(response.getResponseTime()));
    }
    
    @Test
    public void testGetRequestWithQueryParams() {
        // Test GET request with query parameters
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("userId", "1");
        
        ApiResponse response = apiClient.get("/posts", queryParams);
        
        Assert.assertTrue(response.isSuccess(), "GET request with query params should be successful");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.getBody().contains("\"userId\":1"), "Response should filter by userId=1");
        
        System.out.println("GET with Query Params Response: " + response.getBody());
    }
    
    @Test
    public void testPostRequest() {
        // Test POST request with JSON body
        String jsonBody = "{"
                + "\"title\": \"" + StringGenerator.randomAlphanumeric(10) + "\","
                + "\"body\": \"" + StringGenerator.randomAlphanumeric(50) + "\","
                + "\"userId\": " + StringGenerator.randomInt(1, 10)
                + "}";
        
        ApiResponse response = apiClient.post("/posts", jsonBody);
        
        Assert.assertTrue(response.isSuccess(), "POST request should be successful");
        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201 for created resource");
        Assert.assertFalse(response.getBody().isEmpty(), "Response body should not be empty");
        Assert.assertTrue(response.getBody().contains("id"), "Response should contain id field");
        
        System.out.println("POST Response: " + response.getBody());
        System.out.println("POST Request Body: " + jsonBody);
    }
    
    @Test
    public void testPostFormData() {
        // Test POST request with form data
        Map<String, String> formData = new HashMap<>();
        formData.put("title", StringGenerator.randomAlphanumeric(10));
        formData.put("body", StringGenerator.randomAlphanumeric(50));
        formData.put("userId", String.valueOf(StringGenerator.randomInt(1, 10)));
        
        ApiResponse response = apiClient.postForm("/posts", formData);
        
        Assert.assertTrue(response.isSuccess(), "POST form request should be successful");
        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201");
        
        System.out.println("POST Form Response: " + response.getBody());
    }
    
    @Test
    public void testPutRequest() {
        // Test PUT request
        String jsonBody = "{"
                + "\"id\": 1,"
                + "\"title\": \"" + StringGenerator.randomAlphanumeric(10) + "\","
                + "\"body\": \"" + StringGenerator.randomAlphanumeric(50) + "\","
                + "\"userId\": 1"
                + "}";
        
        ApiResponse response = apiClient.put("/posts/1", jsonBody);
        
        Assert.assertTrue(response.isSuccess(), "PUT request should be successful");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.getBody().contains("\"id\":1"), "Response should contain updated id");
        
        System.out.println("PUT Response: " + response.getBody());
    }
    
    @Test
    public void testPatchRequest() {
        // Test PATCH request
        String jsonBody = "{"
                + "\"title\": \"" + StringGenerator.randomAlphanumeric(10) + "\""
                + "}";
        
        ApiResponse response = apiClient.patch("/posts/1", jsonBody);
        
        Assert.assertTrue(response.isSuccess(), "PATCH request should be successful");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        
        System.out.println("PATCH Response: " + response.getBody());
    }
    
    @Test
    public void testDeleteRequest() {
        // Test DELETE request
        ApiResponse response = apiClient.delete("/posts/1");
        
        Assert.assertTrue(response.isSuccess(), "DELETE request should be successful");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        
        System.out.println("DELETE Response: " + response.getBody());
    }
    
    @Test
    public void testCustomHeaders() {
        // Test request with custom headers
        Map<String, String> customHeaders = new HashMap<>();
        customHeaders.put("X-Custom-Header", "CustomValue");
        customHeaders.put("X-Request-ID", StringGenerator.randomUUID());
        
        ApiResponse response = apiClient.get("/posts/1", null, customHeaders);
        
        Assert.assertTrue(response.isSuccess(), "Request with custom headers should be successful");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        
        System.out.println("Custom Headers Response: " + response.getBody());
    }
    
    @Test
    public void testAuthenticationHeaders() {
        // Test different authentication methods
        HeaderManager authHeaderManager = new HeaderManager();
        
        // Test Bearer Token
        authHeaderManager.setBearerToken("test-token-" + StringGenerator.randomAlphanumeric(20));
        HttpClient httpClient1 = HttpClientFactory.createBestAvailableClient();
        ApiClient bearerClient = new ApiClient(httpClient1, config);
        
        ApiResponse bearerResponse = bearerClient.get("/posts/1");
        Assert.assertNotNull(bearerResponse, "Bearer token request should return response");
        
        // Test Basic Auth
        authHeaderManager.clearAuth();
        authHeaderManager.setBasicAuth(java.util.Base64.getEncoder().encodeToString("testuser:testpass".getBytes()));
        HttpClient httpClient2 = HttpClientFactory.createBestAvailableClient();
        ApiClient basicClient = new ApiClient(httpClient2, config);
        
        ApiResponse basicResponse = basicClient.get("/posts/1");
        Assert.assertNotNull(basicResponse, "Basic auth request should return response");
        
        // Test API Key
        authHeaderManager.clearAuth();
        authHeaderManager.setApiKey("X-API-Key", "test-api-key-" + StringGenerator.randomAlphanumeric(16));
        HttpClient httpClient3 = HttpClientFactory.createBestAvailableClient();
        ApiClient apiKeyClient = new ApiClient(httpClient3, config);
        
        ApiResponse apiKeyResponse = apiKeyClient.get("/posts/1");
        Assert.assertNotNull(apiKeyResponse, "API key request should return response");
        
        // Test Session Auth
        authHeaderManager.clearAuth();
        authHeaderManager.setSessionAuth("JSESSIONID", "session-" + StringGenerator.randomAlphanumeric(32));
        HttpClient httpClient4 = HttpClientFactory.createBestAvailableClient();
        ApiClient sessionClient = new ApiClient(httpClient4, config);
        
        ApiResponse sessionResponse = sessionClient.get("/posts/1");
        Assert.assertNotNull(sessionResponse, "Session auth request should return response");
        
        // Clean up clients
        bearerClient.close();
        basicClient.close();
        apiKeyClient.close();
        sessionClient.close();
    }
    
    @Test
    public void testResponseTimeChecking() {
        // Test response time checking functionality
        ApiResponse response = apiClient.get("/posts");
        
        long responseTime = response.getResponseTime();
        
        // Check various SLA requirements
        ResponseTimeChecker.SlaCheckResult realtimeCheck = 
                ResponseTimeChecker.checkSla(responseTime, ResponseTimeChecker.SlaRequirements.REAL_TIME);
        ResponseTimeChecker.SlaCheckResult interactiveCheck = 
                ResponseTimeChecker.checkSla(responseTime, ResponseTimeChecker.SlaRequirements.INTERACTIVE);
        ResponseTimeChecker.SlaCheckResult webStandardCheck = 
                ResponseTimeChecker.checkSla(responseTime, ResponseTimeChecker.SlaRequirements.WEB_STANDARD);
        
        System.out.println("Response Time Analysis:");
        System.out.println("Actual Response Time: " + ResponseTimeChecker.formatResponseTime(responseTime));
        System.out.println("Performance Category: " + ResponseTimeChecker.getPerformanceCategory(responseTime));
        System.out.println("Real-time SLA: " + realtimeCheck);
        System.out.println("Interactive SLA: " + interactiveCheck);
        System.out.println("Web Standard SLA: " + webStandardCheck);
        
        // At least web standard should pass for most APIs
        Assert.assertTrue(webStandardCheck.meetsRequirement(), 
                "Response time should meet web standard SLA (≤1s)");
    }
    
    @Test
    public void testStringGeneratorUtilities() {
        // Demonstrate StringGenerator usage in API testing
        System.out.println("\nString Generator Examples:");
        System.out.println("Random Alphanumeric (10): " + StringGenerator.randomAlphanumeric(10));
        System.out.println("Random Email: " + StringGenerator.randomEmail());
        System.out.println("Random UUID: " + StringGenerator.randomUUID());
        System.out.println("Random Phone: " + StringGenerator.randomPhoneNumber());
        System.out.println("Random Password: " + StringGenerator.randomPassword(12, true));
        System.out.println("Timestamp: " + StringGenerator.timestamp());
        System.out.println("Unique String: " + StringGenerator.uniqueString("test"));
        System.out.println("Random JSON: " + StringGenerator.randomJsonString(3));
        
        // Use in actual API call
        String randomTitle = StringGenerator.uniqueString("ApiTest");
        String jsonBody = "{"
                + "\"title\": \"" + randomTitle + "\","
                + "\"body\": \"" + StringGenerator.randomAlphanumeric(30) + "\","
                + "\"userId\": " + StringGenerator.randomInt(1, 10)
                + "}";
        
        ApiResponse response = apiClient.post("/posts", jsonBody);
        Assert.assertTrue(response.isSuccess(), "POST with generated data should be successful");
        Assert.assertTrue(response.getBody().contains(randomTitle), "Response should contain generated title");
    }
    
    @Test
    public void testBuilderPattern() {
        // Demonstrate ApiClient builder pattern
        ApiClient builderClient = new ApiClient.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com")
                .connectTimeout(5000)
                .readTimeout(10000)
                .addHeader("User-Agent", "TestClient/1.0")
                .addHeader("Accept", "application/json")
                .bearerToken("test-token")
                .build();
        
        ApiResponse response = builderClient.get("/posts/1");
        Assert.assertTrue(response.isSuccess(), "Builder pattern client should work");
        
        builderClient.close();
    }
    
    @Test
    public void testPerformanceAnalysis() {
        // Collect multiple response times for analysis
        int requestCount = 5;
        long[] responseTimes = new long[requestCount];
        
        System.out.println("\nPerformance Analysis - Making " + requestCount + " requests:");
        
        for (int i = 0; i < requestCount; i++) {
            ApiResponse response = apiClient.get("/posts/" + (i + 1));
            responseTimes[i] = response.getResponseTime();
            System.out.println("Request " + (i + 1) + ": " + 
                    ResponseTimeChecker.formatResponseTime(response.getResponseTime()) + 
                    " - " + ResponseTimeChecker.getPerformanceCategory(response.getResponseTime()));
        }
        
        // Generate performance report
        String performanceReport = ResponseTimeChecker.generatePerformanceReport(responseTimes);
        System.out.println("\n" + performanceReport);
        
        // Verify performance metrics
        double avgResponseTime = ResponseTimeChecker.calculateAverageResponseTime(responseTimes);
        long minResponseTime = ResponseTimeChecker.findMinResponseTime(responseTimes);
        long maxResponseTime = ResponseTimeChecker.findMaxResponseTime(responseTimes);
        
        Assert.assertTrue(avgResponseTime > 0, "Average response time should be positive");
        Assert.assertTrue(minResponseTime <= maxResponseTime, "Min should be <= Max response time");
        Assert.assertTrue(minResponseTime > 0, "Min response time should be positive");
    }
}