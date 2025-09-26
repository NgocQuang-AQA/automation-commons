# Automation Commons Library

A Java library for automation testing with Selenium WebDriver, providing common tools and utilities for writing effective test automation.

## Key Features

- **Target Locator System**: Flexible element locating system with parameterization capabilities
- **Task-based Architecture**: Organize code by specific tasks/actions
- **Actor Pattern**: Simulate user behavior through Actor implementation
- **API Testing Framework**: Complete HTTP API testing with GET, POST, PUT, DELETE support
- **Driver Management**: Automatic WebDriver instance management
- **Configuration Management**: Flexible environment configuration management
- **Screenshot Support**: Automatic screenshot capture on test failures
- **Logging Integration**: Detailed logging integration

## Library Structure

```
com.automation.commons
├── ui/                 # Target locators and UI elements
│   ├── Target.java
│   └── CommonTargets.java
├── task/               # Automation tasks/actions
│   ├── BaseTask.java
│   ├── NavigationTask.java
│   └── FormTask.java
├── api/                # API testing framework
│   ├── ApiClient.java
│   ├── ApiConfig.java
│   ├── ApiResponse.java
│   ├── HeaderManager.java
│   ├── StringGenerator.java
│   └── ResponseTimeChecker.java
├── util/               # Utilities and helpers
│   ├── DriverManager.java
│   └── ConfigManager.java
├── AutomationBase.java # Main base class
├── Actor.java          # Actor pattern implementation
└── ScreenshotHelper.java # Screenshot utilities
```

## Installation

### Maven

```xml
<dependency>
    <groupId>com.automation</groupId>
    <artifactId>automation-commons</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
implementation 'com.automation:automation-commons:1.0.0'
```

## Basic Usage

### 1. Create test class extending AutomationBase

```java
public class MyTest extends AutomationBase {
    
    @Test
    public void testLogin() {
        // Launch application
        launchApp("https://example.com");
        
        // Create actor
        Actor user = createActor("TestUser");
        
        // Perform actions
        user.attemptsTo_FillField("username", "testuser")
            .attemptsTo_FillField("password", "password123")
            .attemptsTo_SubmitForm();
        
        // Verify result
        assertTrue(user.verifies_ElementIsPresent(CommonTargets.ELEMENT_BY_TEXT, "Welcome"));
    }
}
```

### 2. Using Target system

```java
// Using predefined targets
Target loginButton = CommonTargets.GENERIC_BUTTON.of("Login");
actor.attemptsTo_Click(loginButton);

// Creating custom targets
Target customButton = Target.createTarget("Custom {0} button", "//button[@data-test='{0}']");
actor.attemptsTo_Click(customButton, "submit");
```

### 3. Using Task classes

```java
// Navigation tasks
NavigationTask nav = getNavigationTask();
nav.navigateTo("https://example.com");
nav.clickMenuItem("Products");
nav.waitForPageLoad(10);

// Form tasks
FormTask form = getFormTask();
form.fillInputByName("email", "test@example.com");
form.selectDropdownByText("country", "Vietnam");
form.checkCheckbox("terms");
form.submitForm();
```

### 4. Driver Management

```java
// Create driver automatically
setupSession(DriverManager.BrowserType.CHROME, false);

// Or create driver manually
WebDriver driver = DriverManager.createDriver(DriverManager.BrowserType.FIREFOX, true);
DriverManager.setDriver(driver);
```

### 5. Configuration

Create `application.properties` file in `src/main/resources`:

```properties
app.base.url=https://your-app.com
browser.default=chrome
browser.headless=false
page.load.timeout=30
screenshot.on.failure=true
```

## Available Targets

### Button Targets
- `GENERIC_BUTTON`: `//button[contains(text(), '{0}')]`
- `SUBMIT_BUTTON`: `//button[@type='submit']`
- `SAVE_BUTTON`: Button containing "Save" text
- `CANCEL_BUTTON`: Button containing "Cancel" text

### Input Targets
- `INPUT_BY_NAME`: `//input[@name='{0}']`
- `INPUT_BY_ID`: `//input[@id='{0}']`
- `TEXTAREA_BY_NAME`: `//textarea[@name='{0}']`

### Form Targets
- `SELECT_BY_NAME`: `//select[@name='{0}']`
- `CHECKBOX_BY_NAME`: `//input[@type='checkbox' and @name='{0}']`
- `RADIO_BY_NAME`: `//input[@type='radio' and @name='{0}']`

## Actor Pattern

The Actor pattern helps simulate user behavior naturally:

```java
Actor customer = createActor("Customer");

customer.attemptsTo_NavigateTo("https://shop.com")
        .attemptsTo_ClickMenuItem("Products")
        .attemptsTo_Click(CommonTargets.GENERIC_BUTTON, "Add to Cart")
        .waitsFor_ElementToBeVisible(CommonTargets.ELEMENT_BY_TEXT, "Item added")
        .attemptsTo_ClickLink("Checkout");
```

## Automatic Screenshots

The library automatically takes screenshots when:
- Tests fail (if `screenshot.on.failure=true`)
- Manually calling `takeScreenshot()` method

```java
// Manual screenshot
String screenshotPath = takeScreenshot("login_page");

// Screenshot with timestamp
String screenshotPath = takeScreenshot();
```

## Logging

The library uses SLF4J with Logback. All actions are automatically logged:

```
2024-01-15 10:30:15 INFO  Actor - TestUser attempts to click on: Login button
2024-01-15 10:30:16 INFO  NavigationTask - Navigating to: https://example.com/dashboard
2024-01-15 10:30:17 INFO  FormTask - Filling input field 'username' with value: testuser
```

## Parallel Testing

The library supports parallel testing with ThreadLocal WebDriver:

```java
@Test(threadPoolSize = 3, invocationCount = 10)
public void parallelTest() {
    setupSession(); // Each thread has its own driver
    // Test logic here
}
```

## Customization

### Creating Custom Tasks

```java
public class CustomTask extends BaseTask {
    public CustomTask(WebDriver driver) {
        super(driver);
    }
    
    public void performCustomAction() {
        // Custom logic here
    }
}
```

### Creating Custom Targets

```java
public class CustomTargets {
    public static final Target PRODUCT_CARD = Target.createTarget(
        "Product {0} card", 
        "//div[@class='product-card' and .//h3[text()='{0}']]"
    );
}
```

## API Testing Features

The API testing framework is designed to be **flexible and framework-agnostic**, supporting multiple HTTP client implementations including **OkHttp**, **Rest Assured**, and **custom implementations**. This allows seamless integration with various testing frameworks like **Serenity BDD**, **TestNG**, **JUnit**, and others.

### 1. Flexible HTTP Client Support

```java
// Auto-detect best available client
HttpClient client = HttpClientFactory.createBestAvailableClient();
ApiClient apiClient = new ApiClient(client);

// Use specific client implementation
HttpClient okHttpClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.OKHTTP);
HttpClient restAssuredClient = HttpClientFactory.createClient(HttpClientFactory.ClientType.REST_ASSURED);

// Check client availability
boolean isRestAssuredAvailable = HttpClientFactory.isClientAvailable(HttpClientFactory.ClientType.REST_ASSURED);
String availableClients = HttpClientFactory.getAvailableClientsInfo();
```

### 2. Basic API Client Usage

```java
// Create API client with flexible backend
ApiClient apiClient = new ApiClient(HttpClientFactory.createBestAvailableClient());

// Configure base URL and endpoints
ApiConfig config = new ApiConfig();
config.setBaseUrl("https://api.example.com");
config.addEndpoint("users", "/users");
config.addEndpoint("posts", "/posts");

ApiClient client = new ApiClient(HttpClientFactory.createBestAvailableClient(), config);

// GET request
ApiResponse response = client.get("/users/1");
assertTrue(response.isSuccess());
assertEquals(200, response.getStatusCode());

// POST request with JSON
String jsonBody = "{\"name\": \"John\", \"email\": \"john@example.com\"}";
ApiResponse postResponse = client.post("/users", jsonBody);

// PUT request
ApiResponse putResponse = client.put("/users/1", jsonBody);

// DELETE request
ApiResponse deleteResponse = client.delete("/users/1");
```

### 2. Authentication Support

```java
// Bearer Token Authentication
HeaderManager headerManager = new HeaderManager();
headerManager.setBearerToken("your-jwt-token");
ApiClient authClient = new ApiClient(HttpClientFactory.createBestAvailableClient(), config, headerManager);

// Basic Authentication
headerManager.setBasicAuth("username", "password");

// API Key Authentication
headerManager.setApiKey("X-API-Key", "your-api-key");

// Session-based Authentication
headerManager.setSessionAuth("JSESSIONID", "session-value");

// Custom Headers
headerManager.addHeader("X-Custom-Header", "custom-value");

// Custom headers for any framework
Map<String, String> customHeaders = new HashMap<>();
customHeaders.put("User-Agent", "MyApp/1.0");
customHeaders.put("Accept", "application/json");
ApiResponse response = authClient.get("/protected-endpoint", customHeaders);
```

### 3. Builder Pattern for API Client

```java
ApiClient client = new ApiClient.Builder()
    .baseUrl("https://api.example.com")
    .connectTimeout(5000)
    .readTimeout(10000)
    .addHeader("User-Agent", "MyApp/1.0")
    .bearerToken("jwt-token")
    .build();
```

### 4. String Generator Utilities

```java
// Generate random test data
String randomEmail = StringGenerator.randomEmail();
String randomUUID = StringGenerator.randomUUID();
String randomPassword = StringGenerator.randomPassword(12, true);
String timestamp = StringGenerator.timestamp();
String uniqueId = StringGenerator.uniqueString("test");

// Generate random strings
String alphanumeric = StringGenerator.randomAlphanumeric(10);
String numeric = StringGenerator.randomNumeric(6);
String alphabetic = StringGenerator.randomAlphabetic(8);

// Generate test JSON/XML
String jsonData = StringGenerator.randomJsonString(5);
String xmlData = StringGenerator.randomXmlString("root", 3);
```

### 5. Response Time Analysis

```java
// Check response time
ApiResponse response = client.get("/api/data");
long responseTime = response.getResponseTime();

// Verify response time meets SLA
boolean acceptable = ResponseTimeChecker.isResponseTimeAcceptable(responseTime, 1000);

// Get performance category
ResponseTimeChecker.PerformanceCategory category = 
    ResponseTimeChecker.getPerformanceCategory(responseTime);

// Check against SLA requirements
ResponseTimeChecker.SlaCheckResult slaResult = 
    ResponseTimeChecker.checkSla(responseTime, ResponseTimeChecker.SlaRequirements.WEB_STANDARD);

// Generate performance report from multiple requests
long[] responseTimes = {150, 200, 180, 220, 190};
String report = ResponseTimeChecker.generatePerformanceReport(responseTimes);
```

### 6. API Response Handling

```java
ApiResponse response = client.get("/users/1");

// Basic response information
int statusCode = response.getStatusCode();
String body = response.getBody();
Map<String, List<String>> headers = response.getHeaders();
long responseTime = response.getResponseTime();
boolean success = response.isSuccess();

// Response validation
boolean isJson = response.isJsonResponse();
boolean containsText = response.bodyContains("expected-text");
boolean fastResponse = response.isResponseTimeLessThan(1000);

// Get specific header
String contentType = response.getHeader("Content-Type");
```

### 7. Form Data and Query Parameters

```java
// POST with form data
Map<String, String> formData = new HashMap<>();
formData.put("username", "testuser");
formData.put("password", "testpass");
ApiResponse formResponse = client.postForm("/login", formData);

// GET with query parameters
Map<String, String> queryParams = new HashMap<>();
queryParams.put("page", "1");
queryParams.put("limit", "10");
ApiResponse queryResponse = client.get("/users", queryParams);
```

### 8. API Configuration Management

```java
ApiConfig config = new ApiConfig();

// Set base configuration
config.setBaseUrl("https://api.example.com");
config.setConnectTimeoutMs(5000);
config.setReadTimeoutMs(10000);
config.setWriteTimeoutMs(10000);

// Add endpoints
config.addEndpoint("users", "/api/v1/users");
config.addEndpoint("posts", "/api/v1/posts");

// Build URLs
String userUrl = config.buildFullUrl("users"); // https://api.example.com/api/v1/users
String userByIdUrl = config.buildFullUrl("users/{id}", "123"); // with path parameter
```

### 9. Serenity BDD Integration

The framework provides seamless integration with Serenity BDD through step libraries:

```java
// Example Serenity BDD step class
public class ApiSteps {
    private SerenityBddIntegrationExample apiSteps = new SerenityBddIntegrationExample();
    
    @Step("Initialize API client")
    public void initializeApiClient() {
        apiSteps.initializeApiClient();
    }
    
    @Step("Send GET request to {0}")
    public void sendGetRequest(String endpoint) {
        apiSteps.sendGetRequest(endpoint);
    }
    
    @Step("Verify response status code is {0}")
    public void verifyResponseStatusCode(int expectedStatusCode) {
        apiSteps.verifyResponseStatusCode(expectedStatusCode);
    }
    
    @Step("Verify response contains text: {0}")
    public void verifyResponseContainsText(String expectedText) {
        apiSteps.verifyResponseContainsText(expectedText);
    }
}
```

### 10. Framework Flexibility

The API framework can be easily integrated with various testing frameworks:

```java
// TestNG Integration
@Test
public void testApiWithTestNG() {
    HttpClient client = HttpClientFactory.createClient(HttpClientFactory.ClientType.REST_ASSURED);
    ApiClient apiClient = new ApiClient(client);
    ApiResponse response = apiClient.get("https://api.example.com/users/1");
    Assert.assertTrue(response.isSuccess());
}

// JUnit 5 Integration
@Test
void testApiWithJUnit5() {
    HttpClient client = HttpClientFactory.createBestAvailableClient();
    ApiClient apiClient = new ApiClient(client);
    ApiResponse response = apiClient.get("https://api.example.com/users/1");
    Assertions.assertTrue(response.isSuccess());
}

// Cucumber Integration
@Given("I have an API client")
public void iHaveAnApiClient() {
    HttpClient client = HttpClientFactory.createBestAvailableClient();
    this.apiClient = new ApiClient(client);
}

@When("I send a GET request to {string}")
public void iSendAGetRequestTo(String endpoint) {
    this.response = apiClient.get(endpoint);
}

@Then("the response status should be {int}")
public void theResponseStatusShouldBe(int expectedStatus) {
    assertEquals(expectedStatus, response.getStatusCode());
}
```

## System Requirements

- Java 11+
- Maven 3.6+
- Selenium WebDriver 4.15+
- TestNG 7.8+ or JUnit 5.10+
- OkHttp 4.12+ (for API testing)
- Rest Assured 5.3+ (optional, for Rest Assured integration)
- Serenity BDD 3.6+ (optional, for Serenity BDD integration)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

MIT License - see LICENSE file for more details.