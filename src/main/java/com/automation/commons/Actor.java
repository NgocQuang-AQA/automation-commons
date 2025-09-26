package com.automation.commons;

import com.automation.commons.task.BaseTask;
import com.automation.commons.task.NavigationTask;
import com.automation.commons.task.FormTask;
import com.automation.commons.ui.Target;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Actor class representing a user performing actions in the application
 */
public class Actor extends BaseTask {
    private static final Logger logger = LoggerFactory.getLogger(Actor.class);
    
    private final String name;
    private final NavigationTask navigationTask;
    private final FormTask formTask;
    
    /**
     * Create an Actor with default name
     * @param driver WebDriver instance
     */
    public Actor(WebDriver driver) {
        this(driver, "DefaultActor");
    }
    
    /**
     * Create a named Actor
     * @param driver WebDriver instance
     * @param name Name of the actor
     */
    public Actor(WebDriver driver, String name) {
        super(driver);
        this.name = name;
        this.navigationTask = new NavigationTask(driver);
        this.formTask = new FormTask(driver);
        logger.info("Created actor: {}", name);
    }
    
    /**
     * Actor attempts to click on a target
     * @param target The target to click
     * @param parameters Parameters for the target locator
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_Click(Target target, Object... parameters) {
        logger.info("{} attempts to click on: {}", name, target.getName());
        click(target, parameters);
        return this;
    }
    
    /**
     * Actor attempts to type text into a target
     * @param target The target input element
     * @param text The text to type
     * @param parameters Parameters for the target locator
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_Type(Target target, String text, Object... parameters) {
        logger.info("{} attempts to type '{}' into: {}", name, text, target.getName());
        type(target, text, parameters);
        return this;
    }
    
    /**
     * Actor attempts to navigate to a URL
     * @param url The URL to navigate to
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_NavigateTo(String url) {
        logger.info("{} attempts to navigate to: {}", name, url);
        navigationTask.navigateTo(url);
        return this;
    }
    
    /**
     * Actor attempts to fill a form field by name
     * @param fieldName The name of the field
     * @param value The value to enter
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_FillField(String fieldName, String value) {
        logger.info("{} attempts to fill field '{}' with: {}", name, fieldName, value);
        formTask.fillInputByName(fieldName, value);
        return this;
    }
    
    /**
     * Actor attempts to select dropdown option
     * @param selectName The name of the select element
     * @param optionText The option text to select
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_SelectOption(String selectName, String optionText) {
        logger.info("{} attempts to select option '{}' from dropdown '{}'", name, optionText, selectName);
        formTask.selectDropdownByText(selectName, optionText);
        return this;
    }
    
    /**
     * Actor attempts to check a checkbox
     * @param checkboxName The name of the checkbox
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_CheckCheckbox(String checkboxName) {
        logger.info("{} attempts to check checkbox: {}", name, checkboxName);
        formTask.checkCheckbox(checkboxName);
        return this;
    }
    
    /**
     * Actor attempts to submit a form
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_SubmitForm() {
        logger.info("{} attempts to submit form", name);
        formTask.submitForm();
        return this;
    }
    
    /**
     * Actor attempts to click a menu item
     * @param menuItemText The text of the menu item
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_ClickMenuItem(String menuItemText) {
        logger.info("{} attempts to click menu item: {}", name, menuItemText);
        navigationTask.clickMenuItem(menuItemText);
        return this;
    }
    
    /**
     * Actor attempts to click a link
     * @param linkText The text of the link
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_ClickLink(String linkText) {
        logger.info("{} attempts to click link: {}", name, linkText);
        navigationTask.clickLink(linkText);
        return this;
    }
    
    /**
     * Actor waits for an element to be visible
     * @param target The target element to wait for
     * @param parameters Parameters for the target locator
     * @return This Actor instance for method chaining
     */
    public Actor waitsFor_ElementToBeVisible(Target target, Object... parameters) {
        logger.info("{} waits for element to be visible: {}", name, target.getName());
        waitForVisible(target, parameters);
        return this;
    }
    
    /**
     * Actor waits for page to load
     * @param timeoutSeconds Timeout in seconds
     * @return This Actor instance for method chaining
     */
    public Actor waitsFor_PageToLoad(int timeoutSeconds) {
        logger.info("{} waits for page to load (timeout: {}s)", name, timeoutSeconds);
        navigationTask.waitForPageLoad(timeoutSeconds);
        return this;
    }
    
    /**
     * Actor waits for a specific URL
     * @param expectedUrl The expected URL
     * @param timeoutSeconds Timeout in seconds
     * @return This Actor instance for method chaining
     */
    public Actor waitsFor_Url(String expectedUrl, int timeoutSeconds) {
        logger.info("{} waits for URL: {} (timeout: {}s)", name, expectedUrl, timeoutSeconds);
        navigationTask.waitForUrl(expectedUrl, timeoutSeconds);
        return this;
    }
    
    /**
     * Actor verifies that an element is present
     * @param target The target element to verify
     * @param parameters Parameters for the target locator
     * @return true if element is present, false otherwise
     */
    public boolean verifies_ElementIsPresent(Target target, Object... parameters) {
        boolean present = isPresent(target, parameters);
        logger.info("{} verifies element is present: {} - Result: {}", name, target.getName(), present);
        return present;
    }
    
    /**
     * Actor gets text from an element
     * @param target The target element
     * @param parameters Parameters for the target locator
     * @return The text content of the element
     */
    public String gets_TextFrom(Target target, Object... parameters) {
        String text = getText(target, parameters);
        logger.info("{} gets text from {}: '{}'", name, target.getName(), text);
        return text;
    }
    
    /**
     * Actor hovers over an element
     * @param target The target element to hover over
     * @param parameters Parameters for the target locator
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_HoverOver(Target target, Object... parameters) {
        logger.info("{} attempts to hover over: {}", name, target.getName());
        hover(target, parameters);
        return this;
    }
    
    /**
     * Actor double clicks on an element
     * @param target The target element to double click
     * @param parameters Parameters for the target locator
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_DoubleClick(Target target, Object... parameters) {
        logger.info("{} attempts to double click on: {}", name, target.getName());
        doubleClick(target, parameters);
        return this;
    }
    
    /**
     * Actor right clicks on an element
     * @param target The target element to right click
     * @param parameters Parameters for the target locator
     * @return This Actor instance for method chaining
     */
    public Actor attemptsTo_RightClick(Target target, Object... parameters) {
        logger.info("{} attempts to right click on: {}", name, target.getName());
        rightClick(target, parameters);
        return this;
    }
    
    /**
     * Get the actor's name
     * @return The name of the actor
     */
    public String getName() {
        return name;
    }
    
    /**
     * Get the NavigationTask instance
     * @return NavigationTask for navigation operations
     */
    public NavigationTask getNavigationTask() {
        return navigationTask;
    }
    
    /**
     * Get the FormTask instance
     * @return FormTask for form operations
     */
    public FormTask getFormTask() {
        return formTask;
    }
    
    @Override
    public String toString() {
        return String.format("Actor{name='%s'}", name);
    }
}