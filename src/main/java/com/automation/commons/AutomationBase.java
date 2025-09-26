package com.automation.commons;

import com.automation.commons.util.DriverManager;
import com.automation.commons.util.ConfigManager;
import com.automation.commons.task.NavigationTask;
import com.automation.commons.task.FormTask;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;

/**
 * Base class for automation tests providing common functionality
 */
public class AutomationBase {
    protected static final Logger logger = LoggerFactory.getLogger(AutomationBase.class);
    
    protected WebDriver driver;
    protected NavigationTask navigationTask;
    protected FormTask formTask;
    protected Actor actor;
    
    /**
     * Setup test session with default browser (Chrome)
     */
    @BeforeMethod
    public void setupSession() {
        setupSession(DriverManager.BrowserType.CHROME, false);
    }
    
    /**
     * Setup test session with specified browser and headless mode
     * @param browserType The browser type to use
     * @param headless Whether to run in headless mode
     */
    @BeforeMethod
    @Parameters({"browser", "headless"})
    public void setupSession(String browser, String headless) {
        DriverManager.BrowserType browserType = DriverManager.BrowserType.valueOf(browser.toUpperCase());
        boolean isHeadless = Boolean.parseBoolean(headless);
        setupSession(browserType, isHeadless);
    }
    
    /**
     * Setup test session with specified parameters
     * @param browserType The browser type to use
     * @param headless Whether to run in headless mode
     */
    public void setupSession(DriverManager.BrowserType browserType, boolean headless) {
        logger.info("Setting up automation session with {} browser (headless: {})", browserType, headless);
        
        // Create and configure WebDriver
        driver = DriverManager.createDriver(browserType, headless);
        DriverManager.setDriver(driver);
        
        // Initialize tasks
        navigationTask = new NavigationTask(driver);
        formTask = new FormTask(driver);
        
        // Initialize actor
        actor = new Actor(driver);
        
        logger.info("Automation session setup completed");
    }
    
    /**
     * Launch application by navigating to the base URL
     */
    public void launchApp() {
        String baseUrl = ConfigManager.getProperty("app.base.url", "http://localhost:8080");
        launchApp(baseUrl);
    }
    
    /**
     * Launch application by navigating to specified URL
     * @param url The URL to navigate to
     */
    public void launchApp(String url) {
        logger.info("Launching application at: {}", url);
        navigationTask.navigateTo(url);
        
        // Wait for page to load
        int pageLoadTimeout = ConfigManager.getIntProperty("page.load.timeout", 30);
        navigationTask.waitForPageLoad(pageLoadTimeout);
        
        logger.info("Application launched successfully");
    }
    
    /**
     * Create and return an Actor instance
     * @return Actor instance for performing actions
     */
    public Actor getActor() {
        if (actor == null) {
            actor = new Actor(driver);
        }
        return actor;
    }
    
    /**
     * Create a named Actor instance
     * @param actorName The name of the actor
     * @return Named Actor instance
     */
    public Actor createActor(String actorName) {
        logger.info("Creating actor: {}", actorName);
        return new Actor(driver, actorName);
    }
    
    /**
     * Get NavigationTask instance
     * @return NavigationTask for navigation operations
     */
    public NavigationTask getNavigationTask() {
        return navigationTask;
    }
    
    /**
     * Get FormTask instance
     * @return FormTask for form operations
     */
    public FormTask getFormTask() {
        return formTask;
    }
    
    /**
     * Get current WebDriver instance
     * @return WebDriver instance
     */
    public WebDriver getDriver() {
        return driver;
    }
    
    /**
     * Take screenshot and save to specified path
     * @param screenshotName The name of the screenshot file
     * @return The path to the saved screenshot
     */
    public String takeScreenshot(String screenshotName) {
        return ScreenshotHelper.takeScreenshot(driver, screenshotName);
    }
    
    /**
     * Take screenshot with timestamp
     * @return The path to the saved screenshot
     */
    public String takeScreenshot() {
        return ScreenshotHelper.takeScreenshot(driver);
    }
    
    /**
     * Wait for specified duration
     * @param seconds Duration in seconds
     */
    public void waitFor(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Wait interrupted", e);
        }
    }
    
    /**
     * Cleanup test session
     */
    @AfterMethod
    public void teardownSession() {
        logger.info("Tearing down automation session");
        
        if (driver != null) {
            try {
                // Take screenshot on failure if configured
                if (ConfigManager.getBooleanProperty("screenshot.on.failure", true)) {
                    takeScreenshot("teardown_" + System.currentTimeMillis());
                }
            } catch (Exception e) {
                logger.warn("Error taking teardown screenshot", e);
            }
            
            DriverManager.quitDriver();
        }
        
        logger.info("Automation session teardown completed");
    }
    
    /**
     * Get current page title
     * @return The current page title
     */
    public String getPageTitle() {
        return navigationTask.getPageTitle();
    }
    
    /**
     * Get current page URL
     * @return The current page URL
     */
    public String getCurrentUrl() {
        return navigationTask.getCurrentUrl();
    }
    
    /**
     * Refresh current page
     */
    public void refreshPage() {
        navigationTask.refresh();
    }
    
    /**
     * Navigate back in browser history
     */
    public void goBack() {
        navigationTask.goBack();
    }
    
    /**
     * Navigate forward in browser history
     */
    public void goForward() {
        navigationTask.goForward();
    }
}