package com.automation.commons.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration manager for handling environment and application settings
 */
public class ConfigManager {
    private static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);
    private static final ConcurrentHashMap<String, Properties> configCache = new ConcurrentHashMap<>();
    private static Properties defaultConfig;
    
    static {
        loadDefaultConfig();
    }
    
    /**
     * Load default configuration from application.properties
     */
    private static void loadDefaultConfig() {
        defaultConfig = new Properties();
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                defaultConfig.load(input);
                logger.info("Loaded default configuration from application.properties");
            } else {
                logger.warn("application.properties not found, using empty default config");
            }
        } catch (IOException e) {
            logger.error("Error loading default configuration", e);
        }
    }
    
    /**
     * Load configuration from a specific file
     * @param configFileName The name of the configuration file
     * @return Properties object
     */
    public static Properties loadConfig(String configFileName) {
        if (configCache.containsKey(configFileName)) {
            return configCache.get(configFileName);
        }
        
        Properties config = new Properties();
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream(configFileName)) {
            if (input != null) {
                config.load(input);
                configCache.put(configFileName, config);
                logger.info("Loaded configuration from: {}", configFileName);
            } else {
                logger.warn("Configuration file not found: {}", configFileName);
            }
        } catch (IOException e) {
            logger.error("Error loading configuration from: " + configFileName, e);
        }
        
        return config;
    }
    
    /**
     * Get property value from default configuration
     * @param key The property key
     * @return The property value, or null if not found
     */
    public static String getProperty(String key) {
        return getProperty(key, null);
    }
    
    /**
     * Get property value from default configuration with default value
     * @param key The property key
     * @param defaultValue The default value if key is not found
     * @return The property value or default value
     */
    public static String getProperty(String key, String defaultValue) {
        // First check system properties
        String value = System.getProperty(key);
        if (value != null) {
            return value;
        }
        
        // Then check environment variables
        value = System.getenv(key);
        if (value != null) {
            return value;
        }
        
        // Finally check default config
        return defaultConfig.getProperty(key, defaultValue);
    }
    
    /**
     * Get property value from specific configuration file
     * @param configFileName The configuration file name
     * @param key The property key
     * @return The property value, or null if not found
     */
    public static String getPropertyFromFile(String configFileName, String key) {
        return getPropertyFromFile(configFileName, key, null);
    }
    
    /**
     * Get property value from specific configuration file with default value
     * @param configFileName The configuration file name
     * @param key The property key
     * @param defaultValue The default value if key is not found
     * @return The property value or default value
     */
    public static String getPropertyFromFile(String configFileName, String key, String defaultValue) {
        Properties config = loadConfig(configFileName);
        return config.getProperty(key, defaultValue);
    }
    
    /**
     * Get integer property value
     * @param key The property key
     * @param defaultValue The default value if key is not found or invalid
     * @return The integer value
     */
    public static int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer value for key '{}': {}", key, value);
            }
        }
        return defaultValue;
    }
    
    /**
     * Get boolean property value
     * @param key The property key
     * @param defaultValue The default value if key is not found
     * @return The boolean value
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value);
        }
        return defaultValue;
    }
    
    /**
     * Get long property value
     * @param key The property key
     * @param defaultValue The default value if key is not found or invalid
     * @return The long value
     */
    public static long getLongProperty(String key, long defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid long value for key '{}': {}", key, value);
            }
        }
        return defaultValue;
    }
    
    /**
     * Set property value in default configuration (runtime only)
     * @param key The property key
     * @param value The property value
     */
    public static void setProperty(String key, String value) {
        defaultConfig.setProperty(key, value);
        logger.debug("Set property: {} = {}", key, value);
    }
    
    /**
     * Get all properties from default configuration
     * @return Properties object
     */
    public static Properties getAllProperties() {
        return new Properties(defaultConfig);
    }
    
    /**
     * Clear configuration cache
     */
    public static void clearCache() {
        configCache.clear();
        logger.info("Configuration cache cleared");
    }
    
    /**
     * Get current environment (dev, test, prod)
     * @return The current environment
     */
    public static String getEnvironment() {
        return getProperty("environment", "dev");
    }
    
    /**
     * Check if running in development environment
     * @return true if in development environment
     */
    public static boolean isDevelopment() {
        return "dev".equalsIgnoreCase(getEnvironment());
    }
    
    /**
     * Check if running in test environment
     * @return true if in test environment
     */
    public static boolean isTest() {
        return "test".equalsIgnoreCase(getEnvironment());
    }
    
    /**
     * Check if running in production environment
     * @return true if in production environment
     */
    public static boolean isProduction() {
        return "prod".equalsIgnoreCase(getEnvironment());
    }
}