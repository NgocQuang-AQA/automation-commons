# Framework Integration Guide

This guide explains how to integrate the automation-commons API testing framework with various testing frameworks and tools.

## Table of Contents

1. [Overview](#overview)
2. [Rest Assured Integration](#rest-assured-integration)
3. [Serenity BDD Integration](#serenity-bdd-integration)
4. [TestNG Integration](#testng-integration)
5. [JUnit 5 Integration](#junit-5-integration)
6. [Cucumber Integration](#cucumber-integration)
7. [Custom HTTP Client Implementation](#custom-http-client-implementation)
8. [Best Practices](#best-practices)

## Overview

The automation-commons API framework is designed with flexibility in mind, using an adapter pattern that allows you to switch between different HTTP client implementations seamlessly. This means you can:

- Use **OkHttp** for lightweight, fast HTTP operations
- Use **Rest Assured** for BDD-style API testing with rich assertions
- Use **custom implementations** for specific requirements
- Switch between implementations without changing your test code

## Rest Assured Integration

### Setup

Add Rest Assured dependency to your project:

```xml
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <version>5.3.2</version>
</dependency>
```

### Usage

```java
// Create Rest Assured-based API client
HttpClient restAssuredClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.REST_ASSURED);
ApiClient apiClient = new ApiClient(restAssuredClient);

// Use exactly the same API as with OkHttp
ApiResponse response = apiClient.get("https://api.example.com/users/1");
assertTrue(response.isSuccess());

// Access Rest Assured specific features when needed
if (restAssuredClient instanceof RestAssuredClientAdapter) {
    RestAssuredClientAdapter adapter = (RestAssuredClientAdapter) restAssuredClient;
    RequestSpecification spec = adapter.getRequestSpecification();
    
    // Use Rest Assured's fluent API directly
    Response restAssuredResponse = spec
        .given()
            .header("Authorization", "Bearer token")
        .when()
            .get("https://api.example.com/users/1")
        .then()
            .statusCode(200)
            .body("name", equalTo("John Doe"))
        .extract().response();
}
```

### Benefits of Rest Assured Integration

- **Rich Assertions**: Use Rest Assured's powerful assertion capabilities
- **JSON/XML Path**: Built-in support for JSONPath and XPath
- **Schema Validation**: Validate responses against JSON/XML schemas
- **BDD Style**: Write tests in a more readable, BDD-style format

## Serenity BDD Integration

### Setup

Add Serenity BDD dependencies to your project:

```xml
<dependency>
    <groupId>net.serenity-bdd</groupId>
    <artifactId>serenity-core</artifactId>
    <version>3.6.12</version>
</dependency>
<dependency>
    <groupId>net.serenity-bdd</groupId>
    <artifactId>serenity-junit5</artifactId>
    <version>3.6.12</version>
</dependency>
```

### Step Library Implementation

```java
import net.thucydides.core.annotations.Step;

public class ApiStepLibrary {
    private ApiClient apiClient;
    private ApiResponse lastResponse;
    
    @Step("Initialize API client with {0} backend")
    public void initializeApiClient(String clientType) {
        HttpClientFactory.ClientType type = HttpClientFactory.ClientType.valueOf(clientType.toUpperCase());
        HttpClient httpClient = HttpClientFactory.createClient(type);
        this.apiClient = new ApiClient(httpClient);
    }
    
    @Step("Send GET request to {0}")
    public void sendGetRequest(String endpoint) {
        this.lastResponse = apiClient.get(endpoint);
    }
    
    @Step("Send POST request to {0} with JSON body")
    public void sendPostRequestWithJson(String endpoint, String jsonBody) {
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        this.lastResponse = apiClient.post(endpoint, headers, jsonBody);
    }
    
    @Step("Verify response status code is {0}")
    public void verifyResponseStatusCode(int expectedStatusCode) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(expectedStatusCode);
    }
    
    @Step("Verify response contains {0}")
    public void verifyResponseContains(String expectedText) {
        assertThat(lastResponse.getBody()).contains(expectedText);
    }
    
    @Step("Verify response time is less than {0}ms")
    public void verifyResponseTime(long maxTimeMs) {
        assertThat(lastResponse.getResponseTime()).isLessThan(maxTimeMs);
    }
}
```

### Test Implementation

```java
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SerenityJUnit5Extension.class)
public class ApiSerenityTest {
    
    ApiStepLibrary apiSteps = new ApiStepLibrary();
    
    @Test
    public void shouldGetUserSuccessfully() {
        apiSteps.initializeApiClient("REST_ASSURED");
        apiSteps.sendGetRequest("https://jsonplaceholder.typicode.com/users/1");
        apiSteps.verifyResponseStatusCode(200);
        apiSteps.verifyResponseContains("Leanne Graham");
        apiSteps.verifyResponseTime(2000);
    }
}
```

## TestNG Integration

```java
import org.testng.annotations.*;
import org.testng.Assert;

public class ApiTestNGTest {
    private ApiClient apiClient;
    
    @BeforeClass
    public void setUp() {
        // Auto-detect best available client
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        this.apiClient = new ApiClient(client);
    }
    
    @Test(groups = "api")
    public void testGetUser() {
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/users/1");
        
        Assert.assertTrue(response.isSuccess());
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertTrue(response.hasBody());
    }
    
    @Test(groups = "api", dependsOnMethods = "testGetUser")
    public void testCreateUser() {
        String jsonBody = "{\"name\": \"Test User\", \"email\": \"test@example.com\"}";
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        
        ApiResponse response = apiClient.post("https://jsonplaceholder.typicode.com/users", headers, jsonBody);
        
        Assert.assertEquals(response.getStatusCode(), 201);
        Assert.assertTrue(response.bodyContains("Test User"));
    }
    
    @DataProvider(name = "endpoints")
    public Object[][] endpointProvider() {
        return new Object[][] {
            {"/users/1", 200},
            {"/users/2", 200},
            {"/users/999", 404}
        };
    }
    
    @Test(dataProvider = "endpoints")
    public void testMultipleEndpoints(String endpoint, int expectedStatus) {
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com" + endpoint);
        Assert.assertEquals(response.getStatusCode(), expectedStatus);
    }
}
```

## JUnit 5 Integration

```java
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class ApiJUnit5Test {
    private ApiClient apiClient;
    
    @BeforeEach
    void setUp() {
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        this.apiClient = new ApiClient(client);
    }
    
    @Test
    @DisplayName("Should successfully get user by ID")
    void shouldGetUserById() {
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/users/1");
        
        Assertions.assertAll(
            () -> Assertions.assertTrue(response.isSuccess()),
            () -> Assertions.assertEquals(200, response.getStatusCode()),
            () -> Assertions.assertTrue(response.hasBody()),
            () -> Assertions.assertTrue(response.bodyContains("Leanne Graham"))
        );
    }
    
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void shouldGetMultipleUsers(int userId) {
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/users/" + userId);
        
        Assertions.assertTrue(response.isSuccess());
        Assertions.assertTrue(response.getResponseTime() < 5000);
    }
    
    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void shouldCompleteRequestWithinTimeout() {
        ApiResponse response = apiClient.get("https://jsonplaceholder.typicode.com/posts");
        Assertions.assertTrue(response.isSuccess());
    }
}
```

## Cucumber Integration

### Feature File

```gherkin
Feature: API Testing with Cucumber
  
  Background:
    Given I have an API client
  
  Scenario: Get user by ID
    When I send a GET request to "https://jsonplaceholder.typicode.com/users/1"
    Then the response status should be 200
    And the response should contain "Leanne Graham"
    And the response time should be less than 2000 ms
  
  Scenario: Create new user
    Given I have a JSON payload:
      """
      {
        "name": "Test User",
        "email": "test@example.com",
        "username": "testuser"
      }
      """
    When I send a POST request to "https://jsonplaceholder.typicode.com/users" with the JSON payload
    Then the response status should be 201
    And the response should contain "Test User"
```

### Step Definitions

```java
import io.cucumber.java.en.*;

public class ApiStepDefinitions {
    private ApiClient apiClient;
    private ApiResponse response;
    private String jsonPayload;
    
    @Given("I have an API client")
    public void iHaveAnApiClient() {
        HttpClient client = HttpClientFactory.createBestAvailableClient();
        this.apiClient = new ApiClient(client);
    }
    
    @Given("I have a JSON payload:")
    public void iHaveAJsonPayload(String payload) {
        this.jsonPayload = payload;
    }
    
    @When("I send a GET request to {string}")
    public void iSendAGetRequestTo(String endpoint) {
        this.response = apiClient.get(endpoint);
    }
    
    @When("I send a POST request to {string} with the JSON payload")
    public void iSendAPostRequestWithJsonPayload(String endpoint) {
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        this.response = apiClient.post(endpoint, headers, jsonPayload);
    }
    
    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode());
    }
    
    @Then("the response should contain {string}")
    public void theResponseShouldContain(String expectedText) {
        assertTrue(response.bodyContains(expectedText));
    }
    
    @Then("the response time should be less than {int} ms")
    public void theResponseTimeShouldBeLessThan(int maxTime) {
        assertTrue(response.getResponseTime() < maxTime);
    }
}
```

## Custom HTTP Client Implementation

You can create your own HTTP client implementation by implementing the `HttpClient` interface:

```java
public class CustomHttpClient implements HttpClient {
    
    @Override
    public ApiResponse get(String url, Map<String, String> headers, Map<String, String> queryParams) {
        // Your custom GET implementation
        return executeCustomRequest("GET", url, headers, null, queryParams, null);
    }
    
    @Override
    public ApiResponse post(String url, Map<String, String> headers, String body) {
        // Your custom POST implementation
        return executeCustomRequest("POST", url, headers, body, null, null);
    }
    
    @Override
    public HttpResponse execute(HttpRequest request) {
        // Your custom execute implementation
        return executeCustomHttpRequest(request);
    }
    
    // Implement other required methods...
    
    private ApiResponse executeCustomRequest(String method, String url, 
                                           Map<String, String> headers, String body,
                                           Map<String, String> queryParams, 
                                           Map<String, String> formData) {
        // Your custom HTTP client logic here
        // Return ApiResponse with appropriate data
    }
    
    private HttpResponse executeCustomHttpRequest(HttpRequest request) {
        // Your custom HTTP request execution logic
        // Return HttpResponse with appropriate data
    }
}

// Usage
HttpClient customClient = new CustomHttpClient();
ApiClient apiClient = new ApiClient(customClient);
```

## Best Practices

### 1. Client Selection Strategy

```java
// Recommended: Auto-detect best available client
HttpClient client = HttpClientFactory.createBestAvailableClient();

// For specific requirements:
if (HttpClientFactory.isClientAvailable(HttpClientFactory.ClientType.REST_ASSURED)) {
    // Use Rest Assured for rich assertions
    client = HttpClientFactory.createClient(HttpClientFactory.ClientType.REST_ASSURED);
} else {
    // Fallback to OkHttp
    client = HttpClientFactory.createClient(HttpClientFactory.ClientType.OKHTTP);
}
```

### 2. Configuration Management

```java
// Centralized configuration
ApiConfig config = new ApiConfig();
config.setBaseUrl(System.getProperty("api.base.url", "https://api.example.com"));
config.setConnectTimeoutMs(Integer.parseInt(System.getProperty("api.timeout.connect", "5000")));
config.setReadTimeoutMs(Integer.parseInt(System.getProperty("api.timeout.read", "10000")));

// Reuse configuration across tests
ApiClient apiClient = new ApiClient(HttpClientFactory.createBestAvailableClient(), config);
```

### 3. Error Handling

```java
try {
    ApiResponse response = apiClient.get("/users/1");
    
    if (!response.isSuccess()) {
        logger.error("API request failed: {} - {}", response.getStatusCode(), response.getBody());
        // Handle error appropriately
    }
    
} catch (Exception e) {
    logger.error("Unexpected error during API call", e);
    // Handle exception
}
```

### 4. Performance Monitoring

```java
// Monitor response times
ApiResponse response = apiClient.get("/users");
ResponseTimeChecker.PerformanceCategory category = 
    ResponseTimeChecker.categorizePerformance(response.getResponseTime());

if (category == ResponseTimeChecker.PerformanceCategory.SLOW) {
    logger.warn("Slow API response detected: {}ms", response.getResponseTime());
}
```

### 5. Test Data Management

```java
// Use StringGenerator for consistent test data
String testEmail = StringGenerator.generateEmail();
String testPhone = StringGenerator.generatePhoneNumber();
String testId = StringGenerator.generateUUID();

// Create test payload
String jsonPayload = String.format(
    "{\"email\": \"%s\", \"phone\": \"%s\", \"id\": \"%s\"}",
    testEmail, testPhone, testId
);
```

This integration guide provides comprehensive examples for using the automation-commons API framework with various testing frameworks while maintaining flexibility and consistency across different implementations.