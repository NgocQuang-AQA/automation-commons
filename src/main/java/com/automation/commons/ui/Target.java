package com.automation.commons.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.text.MessageFormat;

/**
 * Target class for locating web elements with dynamic locators
 */
public class Target {
    private final String name;
    private final String locator;
    private final By by;
    
    private Target(String name, String locator) {
        this.name = name;
        this.locator = locator;
        this.by = By.xpath(locator);
    }
    
    /**
     * Create a new Target with name and XPath locator
     * @param name The descriptive name of the target
     * @param locator The XPath locator string (can contain {0}, {1}, etc. for parameters)
     * @return A new Target instance
     */
    public static Target createTarget(String name, String locator) {
        return new Target(name, locator);
    }
    
    /**
     * Get the locator with parameters substituted
     * @param parameters The parameters to substitute in the locator
     * @return Target with substituted parameters
     */
    public Target of(Object... parameters) {
        String formattedLocator = MessageFormat.format(this.locator, parameters);
        String formattedName = MessageFormat.format(this.name, parameters);
        return new Target(formattedName, formattedLocator);
    }
    
    /**
     * Find the element using the current WebDriver
     * @param driver The WebDriver instance
     * @return The WebElement
     */
    public WebElement findElement(WebDriver driver) {
        return driver.findElement(this.by);
    }
    
    /**
     * Wait for element to be clickable and return it
     * @param driver The WebDriver instance
     * @param timeoutSeconds Timeout in seconds
     * @return The clickable WebElement
     */
    public WebElement waitForClickable(WebDriver driver, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.elementToBeClickable(this.by));
    }
    
    /**
     * Wait for element to be visible and return it
     * @param driver The WebDriver instance
     * @param timeoutSeconds Timeout in seconds
     * @return The visible WebElement
     */
    public WebElement waitForVisible(WebDriver driver, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(this.by));
    }
    
    /**
     * Check if element is present
     * @param driver The WebDriver instance
     * @return true if element is present, false otherwise
     */
    public boolean isPresent(WebDriver driver) {
        try {
            driver.findElement(this.by);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public String getName() {
        return name;
    }
    
    public String getLocator() {
        return locator;
    }
    
    public By getBy() {
        return by;
    }
    
    @Override
    public String toString() {
        return String.format("Target{name='%s', locator='%s'}", name, locator);
    }
}