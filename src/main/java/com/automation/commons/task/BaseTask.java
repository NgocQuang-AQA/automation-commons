package com.automation.commons.task;

import com.automation.commons.ui.Target;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.interactions.Actions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for all automation tasks
 */
public abstract class BaseTask {
    protected static final Logger logger = LoggerFactory.getLogger(BaseTask.class);
    protected WebDriver driver;
    protected int defaultTimeout = 10;
    
    public BaseTask(WebDriver driver) {
        this.driver = driver;
    }
    
    /**
     * Click on a target element
     * @param target The target to click
     * @param parameters Parameters for the target locator
     */
    protected void click(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Clicking on: {}", actualTarget.getName());
        WebElement element = actualTarget.waitForClickable(driver, defaultTimeout);
        element.click();
    }
    
    /**
     * Type text into a target element
     * @param target The target input element
     * @param text The text to type
     * @param parameters Parameters for the target locator
     */
    protected void type(Target target, String text, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Typing '{}' into: {}", text, actualTarget.getName());
        WebElement element = actualTarget.waitForVisible(driver, defaultTimeout);
        element.clear();
        element.sendKeys(text);
    }
    
    /**
     * Clear and type text into a target element
     * @param target The target input element
     * @param text The text to type
     * @param parameters Parameters for the target locator
     */
    protected void clearAndType(Target target, String text, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Clearing and typing '{}' into: {}", text, actualTarget.getName());
        WebElement element = actualTarget.waitForVisible(driver, defaultTimeout);
        element.clear();
        element.sendKeys(text);
    }
    
    /**
     * Select option from dropdown by visible text
     * @param target The target select element
     * @param optionText The option text to select
     * @param parameters Parameters for the target locator
     */
    protected void selectByText(Target target, String optionText, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Selecting option '{}' from: {}", optionText, actualTarget.getName());
        WebElement element = actualTarget.waitForVisible(driver, defaultTimeout);
        Select select = new Select(element);
        select.selectByVisibleText(optionText);
    }
    
    /**
     * Select option from dropdown by value
     * @param target The target select element
     * @param value The option value to select
     * @param parameters Parameters for the target locator
     */
    protected void selectByValue(Target target, String value, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Selecting option with value '{}' from: {}", value, actualTarget.getName());
        WebElement element = actualTarget.waitForVisible(driver, defaultTimeout);
        Select select = new Select(element);
        select.selectByValue(value);
    }
    
    /**
     * Get text from a target element
     * @param target The target element
     * @param parameters Parameters for the target locator
     * @return The element text
     */
    protected String getText(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Getting text from: {}", actualTarget.getName());
        WebElement element = actualTarget.waitForVisible(driver, defaultTimeout);
        return element.getText();
    }
    
    /**
     * Check if target element is present
     * @param target The target element
     * @param parameters Parameters for the target locator
     * @return true if element is present, false otherwise
     */
    protected boolean isPresent(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        boolean present = actualTarget.isPresent(driver);
        logger.info("Element {} is present: {}", actualTarget.getName(), present);
        return present;
    }
    
    /**
     * Wait for target element to be visible
     * @param target The target element
     * @param parameters Parameters for the target locator
     */
    protected void waitForVisible(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Waiting for element to be visible: {}", actualTarget.getName());
        actualTarget.waitForVisible(driver, defaultTimeout);
    }
    
    /**
     * Hover over a target element
     * @param target The target element
     * @param parameters Parameters for the target locator
     */
    protected void hover(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Hovering over: {}", actualTarget.getName());
        WebElement element = actualTarget.waitForVisible(driver, defaultTimeout);
        Actions actions = new Actions(driver);
        actions.moveToElement(element).perform();
    }
    
    /**
     * Double click on a target element
     * @param target The target element
     * @param parameters Parameters for the target locator
     */
    protected void doubleClick(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Double clicking on: {}", actualTarget.getName());
        WebElement element = actualTarget.waitForClickable(driver, defaultTimeout);
        Actions actions = new Actions(driver);
        actions.doubleClick(element).perform();
    }
    
    /**
     * Right click on a target element
     * @param target The target element
     * @param parameters Parameters for the target locator
     */
    protected void rightClick(Target target, Object... parameters) {
        Target actualTarget = parameters.length > 0 ? target.of(parameters) : target;
        logger.info("Right clicking on: {}", actualTarget.getName());
        WebElement element = actualTarget.waitForClickable(driver, defaultTimeout);
        Actions actions = new Actions(driver);
        actions.contextClick(element).perform();
    }
    
    /**
     * Set the default timeout for element waits
     * @param timeoutSeconds Timeout in seconds
     */
    public void setDefaultTimeout(int timeoutSeconds) {
        this.defaultTimeout = timeoutSeconds;
    }
    
    /**
     * Get the current WebDriver instance
     * @return The WebDriver instance
     */
    public WebDriver getDriver() {
        return driver;
    }
}