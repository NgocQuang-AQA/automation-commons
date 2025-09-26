package com.automation.commons.api;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for generating random strings and test data
 */
public class StringGenerator {
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final String ALPHABETIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String NUMERIC = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()_+-=[]{}|;:,.<>?";
    
    private static final Random random = new SecureRandom();

    /**
     * Generate random alphanumeric string
     * @param length desired length
     * @return random string
     */
    public static String randomAlphanumeric(int length) {
        return generateRandomString(ALPHANUMERIC, length);
    }

    /**
     * Generate random alphabetic string
     * @param length desired length
     * @return random string
     */
    public static String randomAlphabetic(int length) {
        return generateRandomString(ALPHABETIC, length);
    }

    /**
     * Generate random numeric string
     * @param length desired length
     * @return random string
     */
    public static String randomNumeric(int length) {
        return generateRandomString(NUMERIC, length);
    }

    /**
     * Generate random string with custom character set
     * @param charset character set to use
     * @param length desired length
     * @return random string
     */
    public static String generateRandomString(String charset, int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            result.append(charset.charAt(random.nextInt(charset.length())));
        }
        return result.toString();
    }

    /**
     * Generate UUID string
     * @return UUID string
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate UUID string without hyphens
     * @return UUID string without hyphens
     */
    public static String randomUUIDWithoutHyphens() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Generate random email address
     * @return random email
     */
    public static String randomEmail() {
        return randomEmail("example.com");
    }

    /**
     * Generate random email address with custom domain
     * @param domain email domain
     * @return random email
     */
    public static String randomEmail(String domain) {
        String username = randomAlphanumeric(8).toLowerCase();
        return username + "@" + domain;
    }

    /**
     * Generate random phone number (US format)
     * @return random phone number
     */
    public static String randomPhoneNumber() {
        return String.format("(%03d) %03d-%04d",
                random.nextInt(900) + 100,
                random.nextInt(900) + 100,
                random.nextInt(9000) + 1000);
    }

    /**
     * Generate random password with mixed characters
     * @param length desired length
     * @param includeSpecialChars whether to include special characters
     * @return random password
     */
    public static String randomPassword(int length, boolean includeSpecialChars) {
        String charset = ALPHANUMERIC;
        if (includeSpecialChars) {
            charset += SPECIAL_CHARS;
        }
        return generateRandomString(charset, length);
    }

    /**
     * Generate random integer within range
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @return random integer
     */
    public static int randomInt(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("Max must be greater than min");
        }
        return random.nextInt(max - min) + min;
    }

    /**
     * Generate random long within range
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @return random long
     */
    public static long randomLong(long min, long max) {
        if (min >= max) {
            throw new IllegalArgumentException("Max must be greater than min");
        }
        return min + (long) (random.nextDouble() * (max - min));
    }

    /**
     * Generate random double within range
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @return random double
     */
    public static double randomDouble(double min, double max) {
        if (min >= max) {
            throw new IllegalArgumentException("Max must be greater than min");
        }
        return min + (random.nextDouble() * (max - min));
    }

    /**
     * Generate random boolean
     * @return random boolean
     */
    public static boolean randomBoolean() {
        return random.nextBoolean();
    }

    /**
     * Generate timestamp string
     * @return current timestamp as string
     */
    public static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    /**
     * Generate timestamp string with custom format
     * @param pattern date time pattern
     * @return formatted timestamp
     */
    public static String timestamp(String pattern) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * Generate unique string with timestamp prefix
     * @param prefix prefix for the string
     * @return unique string
     */
    public static String uniqueString(String prefix) {
        return prefix + "_" + timestamp() + "_" + randomAlphanumeric(4);
    }

    /**
     * Generate random string from array of options
     * @param options array of string options
     * @return randomly selected string
     */
    public static String randomChoice(String... options) {
        if (options == null || options.length == 0) {
            throw new IllegalArgumentException("Options array cannot be null or empty");
        }
        return options[random.nextInt(options.length)];
    }

    /**
     * Generate random JSON string for testing
     * @param keyCount number of key-value pairs
     * @return random JSON string
     */
    public static String randomJsonString(int keyCount) {
        StringBuilder json = new StringBuilder("{");
        for (int i = 0; i < keyCount; i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append('"').append("key").append(i).append('"');
            json.append(":");
            json.append('"').append(randomAlphanumeric(10)).append('"');
        }
        json.append("}");
        return json.toString();
    }

    /**
     * Generate random XML string for testing
     * @param rootElement root element name
     * @param elementCount number of child elements
     * @return random XML string
     */
    public static String randomXmlString(String rootElement, int elementCount) {
        StringBuilder xml = new StringBuilder("<").append(rootElement).append(">");
        for (int i = 0; i < elementCount; i++) {
            String elementName = "element" + i;
            String elementValue = randomAlphanumeric(8);
            xml.append("<").append(elementName).append(">")
               .append(elementValue)
               .append("</").append(elementName).append(">");
        }
        xml.append("</").append(rootElement).append(">");
        return xml.toString();
    }
}