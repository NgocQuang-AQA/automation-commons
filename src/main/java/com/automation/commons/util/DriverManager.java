package com.automation.commons.util;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manager class for WebDriver instances
 */
public class DriverManager {
    private static final Logger logger = LoggerFactory.getLogger(DriverManager.class);
    private static final ConcurrentHashMap<String, WebDriver> drivers = new ConcurrentHashMap<>();
    private static final ThreadLocal<WebDriver> threadLocalDriver = new ThreadLocal<>();
    
    public enum BrowserType {
        CHROME, FIREFOX, EDGE, SAFARI
    }
    
    /**
     * Create and return a WebDriver instance
     * @param browserType The type of browser
     * @param headless Whether to run in headless mode
     * @return WebDriver instance
     */
    public static WebDriver createDriver(BrowserType browserType, boolean headless) {
        WebDriver driver;
        
        switch (browserType) {
            case CHROME:
                driver = createChromeDriver(headless);
                break;
            case FIREFOX:
                driver = createFirefoxDriver(headless);
                break;
            case EDGE:
                driver = createEdgeDriver(headless);
                break;
            case SAFARI:
                driver = createSafariDriver();
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser type: " + browserType);
        }
        
        // Set common configurations
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().window().maximize();
        
        logger.info("Created {} driver (headless: {})", browserType, headless);
        return driver;
    }
    
    /**
     * Create Chrome driver with options
     */
    private static WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        return new ChromeDriver(options);
    }
    
    /**
     * Create Firefox driver with options
     */
    private static WebDriver createFirefoxDriver(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("--headless");
        }
        return new FirefoxDriver(options);
    }
    
    /**
     * Create Edge driver with options
     */
    private static WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        return new EdgeDriver(options);
    }
    
    /**
     * Create Safari driver (headless not supported)
     */
    private static WebDriver createSafariDriver() {
        return new SafariDriver();
    }
    
    /**
     * Set driver for current thread
     * @param driver The WebDriver instance
     */
    public static void setDriver(WebDriver driver) {
        threadLocalDriver.set(driver);
        logger.info("Set driver for thread: {}", Thread.currentThread().getName());
    }
    
    /**
     * Get driver for current thread
     * @return WebDriver instance for current thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = threadLocalDriver.get();
        if (driver == null) {
            throw new RuntimeException("No WebDriver instance found for current thread. Call setDriver() first.");
        }
        return driver;
    }
    
    /**
     * Store driver with a specific key
     * @param key The key to store the driver
     * @param driver The WebDriver instance
     */
    public static void storeDriver(String key, WebDriver driver) {
        drivers.put(key, driver);
        logger.info("Stored driver with key: {}", key);
    }
    
    /**
     * Get driver by key
     * @param key The key of the stored driver
     * @return WebDriver instance
     */
    public static WebDriver getDriver(String key) {
        WebDriver driver = drivers.get(key);
        if (driver == null) {
            throw new RuntimeException("No WebDriver instance found for key: " + key);
        }
        return driver;
    }
    
    /**
     * Quit driver for current thread
     */
    public static void quitDriver() {
        WebDriver driver = threadLocalDriver.get();
        if (driver != null) {
            driver.quit();
            threadLocalDriver.remove();
            logger.info("Quit driver for thread: {}", Thread.currentThread().getName());
        }
    }
    
    /**
     * Quit driver by key
     * @param key The key of the driver to quit
     */
    public static void quitDriver(String key) {
        WebDriver driver = drivers.remove(key);
        if (driver != null) {
            driver.quit();
            logger.info("Quit driver with key: {}", key);
        }
    }
    
    /**
     * Quit all stored drivers
     */
    public static void quitAllDrivers() {
        logger.info("Quitting all drivers");
        
        // Quit thread local driver
        quitDriver();
        
        // Quit all stored drivers
        for (String key : drivers.keySet()) {
            quitDriver(key);
        }
        
        drivers.clear();
    }
    
    /**
     * Check if driver exists for current thread
     * @return true if driver exists, false otherwise
     */
    public static boolean hasDriver() {
        return threadLocalDriver.get() != null;
    }
    
    /**
     * Check if driver exists for given key
     * @param key The key to check
     * @return true if driver exists, false otherwise
     */
    public static boolean hasDriver(String key) {
        return drivers.containsKey(key);
    }
}