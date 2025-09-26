package com.automation.commons.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Example demonstrating how to integrate the flexible API framework with Serenity BDD
 * 
 * To use this with Serenity BDD:
 * 1. Add Serenity BDD dependencies to your pom.xml
 * 2. Extend this class or use it as a step library
 * 3. Use @Step annotations for better reporting
 * 4. Configure Serenity properties as needed
 * 
 * Example Serenity BDD dependencies:
 * <dependency>
 *     <groupId>net.serenity-bdd</groupId>
 *     <artifactId>serenity-core</artifactId>
 *     <version>3.6.12</version>
 * </dependency>
 * <dependency>
 *     <groupId>net.serenity-bdd</groupId>
 *     <artifactId>serenity-junit5</artifactId>
 *     <version>3.6.12</version>
 * </dependency>
 */
public class SerenityBddIntegrationExample {
    
    private static final Logger logger = LoggerFactory.getLogger(SerenityBddIntegrationExample.class);
    private ApiClient apiClient;
    private ApiResponse lastResponse;
    
    /**
     * Initialize API client with best available HTTP client
     * In Serenity BDD, you can annotate this with @Step
     */
    // @Step("Initialize API client")
    public void initializeApiClient() {
        HttpClient httpClient = HttpClientFactory.createBestAvailableClient();
        this.apiClient = new ApiClient(httpClient);
        logger.info("API client initialized with: {}", httpClient.getClass().getSimpleName());
    }
    
    /**
     * Initialize API client with specific client type
     * @param clientType the HTTP client type to use
     */
    // @Step("Initialize API client with {0}")
    public void initializeApiClientWith(HttpClientFactory.ClientType clientType) {
        HttpClient httpClient = HttpClientFactory.createClient(clientType);
        this.apiClient = new ApiClient(httpClient);
        logger.info("API client initialized with: {}", clientType);
    }
    
    /**
     * Send GET request to specified endpoint
     * @param endpoint the API endpoint
     */
    // @Step("Send GET request to {0}")
    public void sendGetRequest(String endpoint) {
        logger.info("Sending GET request to: {}", endpoint);
        this.lastResponse = apiClient.get(endpoint);
        logger.info("Response received: {} in {}ms", 
                lastResponse.getStatusCode(), lastResponse.getResponseTime());
    }
    
    /**
     * Send GET request with custom headers
     * @param endpoint the API endpoint
     * @param headers custom headers
     */
    // @Step("Send GET request to {0} with custom headers")
    public void sendGetRequestWithHeaders(String endpoint, Map<String, String> headers) {
        logger.info("Sending GET request to: {} with headers: {}", endpoint, headers);
        this.lastResponse = apiClient.get(endpoint, headers);
        logger.info("Response received: {} in {}ms", 
                lastResponse.getStatusCode(), lastResponse.getResponseTime());
    }
    
    /**
     * Send POST request with JSON body
     * @param endpoint the API endpoint
     * @param jsonBody JSON request body
     */
    // @Step("Send POST request to {0} with JSON body")
    public void sendPostRequestWithJson(String endpoint, String jsonBody) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        
        logger.info("Sending POST request to: {} with JSON body", endpoint);
        this.lastResponse = apiClient.post(endpoint, jsonBody, headers);
        logger.info("Response received: {} in {}ms", 
                lastResponse.getStatusCode(), lastResponse.getResponseTime());
    }
    
    /**
     * Send POST request with form data
     * @param endpoint the API endpoint
     * @param formData form data
     */
    // @Step("Send POST request to {0} with form data")
    public void sendPostRequestWithFormData(String endpoint, Map<String, String> formData) {
        logger.info("Sending POST request to: {} with form data: {}", endpoint, formData);
        this.lastResponse = apiClient.postForm(endpoint, null, formData);
        logger.info("Response received: {} in {}ms", 
                lastResponse.getStatusCode(), lastResponse.getResponseTime());
    }
    
    /**
     * Send PUT request with JSON body
     * @param endpoint the API endpoint
     * @param jsonBody JSON request body
     */
    // @Step("Send PUT request to {0} with JSON body")
    public void sendPutRequestWithJson(String endpoint, String jsonBody) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        
        logger.info("Sending PUT request to: {} with JSON body", endpoint);
        this.lastResponse = apiClient.put(endpoint, jsonBody, headers);
        logger.info("Response received: {} in {}ms", 
                lastResponse.getStatusCode(), lastResponse.getResponseTime());
    }
    
    /**
     * Send DELETE request
     * @param endpoint the API endpoint
     */
    // @Step("Send DELETE request to {0}")
    public void sendDeleteRequest(String endpoint) {
        logger.info("Sending DELETE request to: {}", endpoint);
        this.lastResponse = apiClient.delete(endpoint);
        logger.info("Response received: {} in {}ms", 
                lastResponse.getStatusCode(), lastResponse.getResponseTime());
    }
    
    /**
     * Verify response status code
     * @param expectedStatusCode expected status code
     */
    // @Step("Verify response status code is {0}")
    public void verifyResponseStatusCode(int expectedStatusCode) {
        if (lastResponse == null) {
            throw new IllegalStateException("No response available. Send a request first.");
        }
        
        int actualStatusCode = lastResponse.getStatusCode();
        logger.info("Verifying status code: expected={}, actual={}", expectedStatusCode, actualStatusCode);
        
        if (actualStatusCode != expectedStatusCode) {
            throw new AssertionError(String.format(
                    "Expected status code %d but got %d", expectedStatusCode, actualStatusCode));
        }
    }
    
    /**
     * Verify response is successful (2xx status codes)
     */
    // @Step("Verify response is successful")
    public void verifyResponseIsSuccessful() {
        if (lastResponse == null) {
            throw new IllegalStateException("No response available. Send a request first.");
        }
        
        logger.info("Verifying response is successful: status={}", lastResponse.getStatusCode());
        
        if (!lastResponse.isSuccess()) {
            throw new AssertionError(String.format(
                    "Expected successful response but got status code %d", lastResponse.getStatusCode()));
        }
    }
    
    /**
     * Verify response contains text
     * @param expectedText expected text in response body
     */
    // @Step("Verify response contains text: {0}")
    public void verifyResponseContainsText(String expectedText) {
        if (lastResponse == null) {
            throw new IllegalStateException("No response available. Send a request first.");
        }
        
        String responseBody = lastResponse.getBody();
        logger.info("Verifying response contains text: '{}'", expectedText);
        
        if (responseBody == null || !responseBody.contains(expectedText)) {
            throw new AssertionError(String.format(
                    "Expected response to contain '%s' but it was not found", expectedText));
        }
    }
    
    /**
     * Verify response time is within acceptable range
     * @param maxResponseTimeMs maximum acceptable response time in milliseconds
     */
    // @Step("Verify response time is within {0}ms")
    public void verifyResponseTime(long maxResponseTimeMs) {
        if (lastResponse == null) {
            throw new IllegalStateException("No response available. Send a request first.");
        }
        
        long actualResponseTime = lastResponse.getResponseTime();
        logger.info("Verifying response time: expected<={}ms, actual={}ms", 
                maxResponseTimeMs, actualResponseTime);
        
        if (actualResponseTime > maxResponseTimeMs) {
            throw new AssertionError(String.format(
                    "Response time %dms exceeded maximum allowed %dms", 
                    actualResponseTime, maxResponseTimeMs));
        }
    }
    
    /**
     * Verify response has specific header
     * @param headerName header name
     * @param expectedValue expected header value (null to just check presence)
     */
    // @Step("Verify response has header {0} with value {1}")
    public void verifyResponseHeader(String headerName, String expectedValue) {
        if (lastResponse == null) {
            throw new IllegalStateException("No response available. Send a request first.");
        }
        
        logger.info("Verifying response header: {}={}", headerName, expectedValue);
        
        String actualHeaderValue = lastResponse.getHeader(headerName);
        if (actualHeaderValue == null) {
            throw new AssertionError(String.format(
                    "Expected header '%s' not found in response", headerName));
        }
        
        if (expectedValue != null) {
            if (!actualHeaderValue.equals(expectedValue)) {
                throw new AssertionError(String.format(
                        "Expected header '%s' to have value '%s' but got '%s'", 
                        headerName, expectedValue, actualHeaderValue));
            }
        }
    }
    
    /**
     * Get the last API response for further analysis
     * @return last API response
     */
    public ApiResponse getLastResponse() {
        return lastResponse;
    }
    
    /**
     * Generate test data using StringGenerator
     * @param dataType type of data to generate
     * @return generated test data
     */
    // @Step("Generate test data of type {0}")
    public String generateTestData(String dataType) {
        logger.info("Generating test data of type: {}", dataType);
        
        switch (dataType.toLowerCase()) {
            case "email":
                return StringGenerator.randomEmail();
            case "phone":
                return StringGenerator.randomPhoneNumber();
            case "uuid":
                return StringGenerator.randomUUID();
            case "alphanumeric":
                return StringGenerator.randomAlphanumeric(10);
            case "numeric":
                return StringGenerator.randomNumeric(8);
            case "password":
                return StringGenerator.randomPassword(12, true);
            default:
                return StringGenerator.randomAlphanumeric(10);
        }
    }
    
    /**
     * Analyze response performance
     */
    // @Step("Analyze response performance")
    public void analyzeResponsePerformance() {
        if (lastResponse == null) {
            throw new IllegalStateException("No response available. Send a request first.");
        }
        
        long responseTime = lastResponse.getResponseTime();
        ResponseTimeChecker.PerformanceCategory category = 
                ResponseTimeChecker.getPerformanceCategory(responseTime);
        
        logger.info("Response performance analysis:");
        logger.info("  Response Time: {}ms", responseTime);
        logger.info("  Performance Category: {}", category);
        logger.info("  Is Acceptable (≤1s): {}", ResponseTimeChecker.isResponseTimeAcceptable(responseTime, 1000));
        logger.info("  Response Time: {}ms", responseTime);
    }
}