package com.automation.commons.task;

import com.automation.commons.ui.CommonTargets;
import com.automation.commons.ui.Target;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;

/**
 * Task for handling navigation operations
 */
public class NavigationTask extends BaseTask {
    
    public NavigationTask(WebDriver driver) {
        super(driver);
    }
    
    /**
     * Navigate to a specific URL
     * @param url The URL to navigate to
     */
    public void navigateTo(String url) {
        logger.info("Navigating to: {}", url);
        driver.get(url);
    }
    
    /**
     * Click on a navigation menu item
     * @param menuItemText The text of the menu item
     */
    public void clickMenuItem(String menuItemText) {
        logger.info("Clicking menu item: {}", menuItemText);
        click(CommonTargets.NAV_MENU_ITEM, menuItemText);
    }
    
    /**
     * Click on a link by its text
     * @param linkText The text of the link
     */
    public void clickLink(String linkText) {
        logger.info("Clicking link: {}", linkText);
        click(CommonTargets.LINK_BY_TEXT, linkText);
    }
    
    /**
     * Click on a breadcrumb item
     * @param breadcrumbText The text of the breadcrumb
     */
    public void clickBreadcrumb(String breadcrumbText) {
        logger.info("Clicking breadcrumb: {}", breadcrumbText);
        click(CommonTargets.BREADCRUMB_ITEM, breadcrumbText);
    }
    
    /**
     * Go back in browser history
     */
    public void goBack() {
        logger.info("Going back in browser history");
        driver.navigate().back();
    }
    
    /**
     * Go forward in browser history
     */
    public void goForward() {
        logger.info("Going forward in browser history");
        driver.navigate().forward();
    }
    
    /**
     * Refresh the current page
     */
    public void refresh() {
        logger.info("Refreshing the page");
        driver.navigate().refresh();
    }
    
    /**
     * Wait for page to load completely
     * @param timeoutSeconds Timeout in seconds
     */
    public void waitForPageLoad(int timeoutSeconds) {
        logger.info("Waiting for page to load");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(webDriver -> ((org.openqa.selenium.JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }
    
    /**
     * Wait for a specific URL to load
     * @param expectedUrl The expected URL
     * @param timeoutSeconds Timeout in seconds
     */
    public void waitForUrl(String expectedUrl, int timeoutSeconds) {
        logger.info("Waiting for URL: {}", expectedUrl);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(ExpectedConditions.urlContains(expectedUrl));
    }
    
    /**
     * Wait for page title to contain specific text
     * @param titleText The expected title text
     * @param timeoutSeconds Timeout in seconds
     */
    public void waitForTitle(String titleText, int timeoutSeconds) {
        logger.info("Waiting for page title to contain: {}", titleText);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(ExpectedConditions.titleContains(titleText));
    }
    
    /**
     * Get current page URL
     * @return The current URL
     */
    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.info("Current URL: {}", url);
        return url;
    }
    
    /**
     * Get current page title
     * @return The current page title
     */
    public String getPageTitle() {
        String title = driver.getTitle();
        logger.info("Current page title: {}", title);
        return title;
    }
    
    /**
     * Switch to a new window/tab
     * @param windowIndex The index of the window to switch to (0-based)
     */
    public void switchToWindow(int windowIndex) {
        logger.info("Switching to window index: {}", windowIndex);
        String[] windowHandles = driver.getWindowHandles().toArray(new String[0]);
        if (windowIndex < windowHandles.length) {
            driver.switchTo().window(windowHandles[windowIndex]);
        } else {
            throw new RuntimeException("Window index " + windowIndex + " does not exist");
        }
    }
    
    /**
     * Close current window/tab
     */
    public void closeCurrentWindow() {
        logger.info("Closing current window");
        driver.close();
    }
}