package com.automation.commons;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Helper class for taking screenshots during automation tests
 */
public class ScreenshotHelper {
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotHelper.class);
    private static final String DEFAULT_SCREENSHOT_DIR = "screenshots";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS");
    
    /**
     * Take screenshot with timestamp as filename
     * @param driver WebDriver instance
     * @return Path to the saved screenshot
     */
    public static String takeScreenshot(WebDriver driver) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        return takeScreenshot(driver, "screenshot_" + timestamp);
    }
    
    /**
     * Take screenshot with custom filename
     * @param driver WebDriver instance
     * @param fileName Name of the screenshot file (without extension)
     * @return Path to the saved screenshot
     */
    public static String takeScreenshot(WebDriver driver, String fileName) {
        return takeScreenshot(driver, fileName, DEFAULT_SCREENSHOT_DIR);
    }
    
    /**
     * Take screenshot with custom filename and directory
     * @param driver WebDriver instance
     * @param fileName Name of the screenshot file (without extension)
     * @param directory Directory to save the screenshot
     * @return Path to the saved screenshot
     */
    public static String takeScreenshot(WebDriver driver, String fileName, String directory) {
        try {
            // Ensure driver supports screenshots
            if (!(driver instanceof TakesScreenshot)) {
                logger.error("WebDriver does not support taking screenshots");
                return null;
            }
            
            // Create directory if it doesn't exist
            Path dirPath = Paths.get(directory);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
                logger.info("Created screenshot directory: {}", directory);
            }
            
            // Take screenshot
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            
            // Prepare destination file
            String fullFileName = fileName.endsWith(".png") ? fileName : fileName + ".png";
            Path destinationPath = dirPath.resolve(fullFileName);
            File destinationFile = destinationPath.toFile();
            
            // Copy screenshot to destination
            Files.copy(sourceFile.toPath(), destinationPath);
            
            String absolutePath = destinationFile.getAbsolutePath();
            logger.info("Screenshot saved: {}", absolutePath);
            return absolutePath;
            
        } catch (IOException e) {
            logger.error("Error taking screenshot", e);
            return null;
        }
    }
    
    /**
     * Take screenshot on test failure
     * @param driver WebDriver instance
     * @param testName Name of the failed test
     * @return Path to the saved screenshot
     */
    public static String takeFailureScreenshot(WebDriver driver, String testName) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String fileName = String.format("FAILURE_%s_%s", testName, timestamp);
        return takeScreenshot(driver, fileName, "screenshots/failures");
    }
    
    /**
     * Take screenshot for test step
     * @param driver WebDriver instance
     * @param testName Name of the test
     * @param stepName Name of the test step
     * @return Path to the saved screenshot
     */
    public static String takeStepScreenshot(WebDriver driver, String testName, String stepName) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String fileName = String.format("%s_%s_%s", testName, stepName, timestamp);
        return takeScreenshot(driver, fileName, "screenshots/steps");
    }
    
    /**
     * Take screenshot as byte array
     * @param driver WebDriver instance
     * @return Screenshot as byte array, or null if failed
     */
    public static byte[] takeScreenshotAsBytes(WebDriver driver) {
        try {
            if (!(driver instanceof TakesScreenshot)) {
                logger.error("WebDriver does not support taking screenshots");
                return null;
            }
            
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            return takesScreenshot.getScreenshotAs(OutputType.BYTES);
            
        } catch (Exception e) {
            logger.error("Error taking screenshot as bytes", e);
            return null;
        }
    }
    
    /**
     * Take screenshot as base64 string
     * @param driver WebDriver instance
     * @return Screenshot as base64 string, or null if failed
     */
    public static String takeScreenshotAsBase64(WebDriver driver) {
        try {
            if (!(driver instanceof TakesScreenshot)) {
                logger.error("WebDriver does not support taking screenshots");
                return null;
            }
            
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            return takesScreenshot.getScreenshotAs(OutputType.BASE64);
            
        } catch (Exception e) {
            logger.error("Error taking screenshot as base64", e);
            return null;
        }
    }
    
    /**
     * Clean up old screenshots
     * @param directory Directory containing screenshots
     * @param daysOld Delete screenshots older than this many days
     */
    public static void cleanupOldScreenshots(String directory, int daysOld) {
        try {
            Path dirPath = Paths.get(directory);
            if (!Files.exists(dirPath)) {
                return;
            }
            
            long cutoffTime = System.currentTimeMillis() - (daysOld * 24L * 60L * 60L * 1000L);
            
            Files.walk(dirPath)
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".png"))
                    .filter(path -> {
                        try {
                            return Files.getLastModifiedTime(path).toMillis() < cutoffTime;
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                            logger.debug("Deleted old screenshot: {}", path);
                        } catch (IOException e) {
                            logger.warn("Failed to delete old screenshot: {}", path, e);
                        }
                    });
                    
            logger.info("Cleaned up screenshots older than {} days in directory: {}", daysOld, directory);
            
        } catch (IOException e) {
            logger.error("Error cleaning up old screenshots", e);
        }
    }
    
    /**
     * Get default screenshot directory
     * @return Default screenshot directory path
     */
    public static String getDefaultScreenshotDirectory() {
        return DEFAULT_SCREENSHOT_DIR;
    }
}