package com.automation.commons.api;

import java.util.concurrent.TimeUnit;

/**
 * Utility class for checking API response times and performance metrics
 */
public class ResponseTimeChecker {
    
    /**
     * Check if response time is within acceptable limit
     * @param responseTimeMs response time in milliseconds
     * @param maxAcceptableMs maximum acceptable time in milliseconds
     * @return true if response time is acceptable
     */
    public static boolean isResponseTimeAcceptable(long responseTimeMs, long maxAcceptableMs) {
        return responseTimeMs <= maxAcceptableMs;
    }
    
    /**
     * Check if response time is within acceptable limit with custom time unit
     * @param responseTime response time
     * @param maxAcceptable maximum acceptable time
     * @param timeUnit time unit for both values
     * @return true if response time is acceptable
     */
    public static boolean isResponseTimeAcceptable(long responseTime, long maxAcceptable, TimeUnit timeUnit) {
        long responseTimeMs = timeUnit.toMillis(responseTime);
        long maxAcceptableMs = timeUnit.toMillis(maxAcceptable);
        return isResponseTimeAcceptable(responseTimeMs, maxAcceptableMs);
    }
    
    /**
     * Get performance category based on response time
     * @param responseTimeMs response time in milliseconds
     * @return performance category
     */
    public static PerformanceCategory getPerformanceCategory(long responseTimeMs) {
        if (responseTimeMs <= 100) {
            return PerformanceCategory.EXCELLENT;
        } else if (responseTimeMs <= 300) {
            return PerformanceCategory.GOOD;
        } else if (responseTimeMs <= 1000) {
            return PerformanceCategory.ACCEPTABLE;
        } else if (responseTimeMs <= 3000) {
            return PerformanceCategory.SLOW;
        } else {
            return PerformanceCategory.VERY_SLOW;
        }
    }
    
    /**
     * Format response time for display
     * @param responseTimeMs response time in milliseconds
     * @return formatted string
     */
    public static String formatResponseTime(long responseTimeMs) {
        if (responseTimeMs < 1000) {
            return responseTimeMs + "ms";
        } else if (responseTimeMs < 60000) {
            return String.format("%.2fs", responseTimeMs / 1000.0);
        } else {
            long minutes = responseTimeMs / 60000;
            long seconds = (responseTimeMs % 60000) / 1000;
            return String.format("%dm %ds", minutes, seconds);
        }
    }
    
    /**
     * Calculate average response time from multiple measurements
     * @param responseTimes array of response times in milliseconds
     * @return average response time
     */
    public static double calculateAverageResponseTime(long[] responseTimes) {
        if (responseTimes == null || responseTimes.length == 0) {
            throw new IllegalArgumentException("Response times array cannot be null or empty");
        }
        
        long sum = 0;
        for (long responseTime : responseTimes) {
            sum += responseTime;
        }
        return (double) sum / responseTimes.length;
    }
    
    /**
     * Find minimum response time from multiple measurements
     * @param responseTimes array of response times in milliseconds
     * @return minimum response time
     */
    public static long findMinResponseTime(long[] responseTimes) {
        if (responseTimes == null || responseTimes.length == 0) {
            throw new IllegalArgumentException("Response times array cannot be null or empty");
        }
        
        long min = responseTimes[0];
        for (long responseTime : responseTimes) {
            if (responseTime < min) {
                min = responseTime;
            }
        }
        return min;
    }
    
    /**
     * Find maximum response time from multiple measurements
     * @param responseTimes array of response times in milliseconds
     * @return maximum response time
     */
    public static long findMaxResponseTime(long[] responseTimes) {
        if (responseTimes == null || responseTimes.length == 0) {
            throw new IllegalArgumentException("Response times array cannot be null or empty");
        }
        
        long max = responseTimes[0];
        for (long responseTime : responseTimes) {
            if (responseTime > max) {
                max = responseTime;
            }
        }
        return max;
    }
    
    /**
     * Calculate percentile response time
     * @param responseTimes array of response times in milliseconds (will be sorted)
     * @param percentile percentile to calculate (0-100)
     * @return percentile response time
     */
    public static long calculatePercentile(long[] responseTimes, int percentile) {
        if (responseTimes == null || responseTimes.length == 0) {
            throw new IllegalArgumentException("Response times array cannot be null or empty");
        }
        if (percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }
        
        // Sort the array
        long[] sortedTimes = responseTimes.clone();
        java.util.Arrays.sort(sortedTimes);
        
        if (percentile == 0) {
            return sortedTimes[0];
        }
        if (percentile == 100) {
            return sortedTimes[sortedTimes.length - 1];
        }
        
        double index = (percentile / 100.0) * (sortedTimes.length - 1);
        int lowerIndex = (int) Math.floor(index);
        int upperIndex = (int) Math.ceil(index);
        
        if (lowerIndex == upperIndex) {
            return sortedTimes[lowerIndex];
        }
        
        double weight = index - lowerIndex;
        return Math.round(sortedTimes[lowerIndex] * (1 - weight) + sortedTimes[upperIndex] * weight);
    }
    
    /**
     * Generate performance report from response times
     * @param responseTimes array of response times in milliseconds
     * @return performance report string
     */
    public static String generatePerformanceReport(long[] responseTimes) {
        if (responseTimes == null || responseTimes.length == 0) {
            return "No response times to analyze";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("Performance Report:\n");
        report.append("==================\n");
        report.append(String.format("Total Requests: %d\n", responseTimes.length));
        report.append(String.format("Average Response Time: %s\n", formatResponseTime(Math.round(calculateAverageResponseTime(responseTimes)))));
        report.append(String.format("Min Response Time: %s\n", formatResponseTime(findMinResponseTime(responseTimes))));
        report.append(String.format("Max Response Time: %s\n", formatResponseTime(findMaxResponseTime(responseTimes))));
        report.append(String.format("50th Percentile (Median): %s\n", formatResponseTime(calculatePercentile(responseTimes, 50))));
        report.append(String.format("90th Percentile: %s\n", formatResponseTime(calculatePercentile(responseTimes, 90))));
        report.append(String.format("95th Percentile: %s\n", formatResponseTime(calculatePercentile(responseTimes, 95))));
        report.append(String.format("99th Percentile: %s\n", formatResponseTime(calculatePercentile(responseTimes, 99))));
        
        // Performance distribution
        int excellent = 0, good = 0, acceptable = 0, slow = 0, verySlow = 0;
        for (long responseTime : responseTimes) {
            switch (getPerformanceCategory(responseTime)) {
                case EXCELLENT: excellent++; break;
                case GOOD: good++; break;
                case ACCEPTABLE: acceptable++; break;
                case SLOW: slow++; break;
                case VERY_SLOW: verySlow++; break;
            }
        }
        
        report.append("\nPerformance Distribution:\n");
        report.append(String.format("Excellent (≤100ms): %d (%.1f%%)\n", excellent, (excellent * 100.0 / responseTimes.length)));
        report.append(String.format("Good (≤300ms): %d (%.1f%%)\n", good, (good * 100.0 / responseTimes.length)));
        report.append(String.format("Acceptable (≤1s): %d (%.1f%%)\n", acceptable, (acceptable * 100.0 / responseTimes.length)));
        report.append(String.format("Slow (≤3s): %d (%.1f%%)\n", slow, (slow * 100.0 / responseTimes.length)));
        report.append(String.format("Very Slow (>3s): %d (%.1f%%)\n", verySlow, (verySlow * 100.0 / responseTimes.length)));
        
        return report.toString();
    }
    
    /**
     * Check if response time meets SLA requirements
     * @param responseTimeMs response time in milliseconds
     * @param slaRequirements SLA requirements
     * @return SLA check result
     */
    public static SlaCheckResult checkSla(long responseTimeMs, SlaRequirements slaRequirements) {
        boolean meetsRequirement = responseTimeMs <= slaRequirements.getMaxResponseTimeMs();
        PerformanceCategory category = getPerformanceCategory(responseTimeMs);
        
        return new SlaCheckResult(meetsRequirement, responseTimeMs, slaRequirements.getMaxResponseTimeMs(), category);
    }
    
    /**
     * Performance categories based on response time
     */
    public enum PerformanceCategory {
        EXCELLENT("Excellent", "≤100ms"),
        GOOD("Good", "≤300ms"),
        ACCEPTABLE("Acceptable", "≤1s"),
        SLOW("Slow", "≤3s"),
        VERY_SLOW("Very Slow", ">3s");
        
        private final String description;
        private final String threshold;
        
        PerformanceCategory(String description, String threshold) {
            this.description = description;
            this.threshold = threshold;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getThreshold() {
            return threshold;
        }
        
        @Override
        public String toString() {
            return description + " (" + threshold + ")";
        }
    }
    
    /**
     * SLA requirements for response time
     */
    public static class SlaRequirements {
        private final long maxResponseTimeMs;
        private final String description;
        
        public SlaRequirements(long maxResponseTimeMs, String description) {
            this.maxResponseTimeMs = maxResponseTimeMs;
            this.description = description;
        }
        
        public long getMaxResponseTimeMs() {
            return maxResponseTimeMs;
        }
        
        public String getDescription() {
            return description;
        }
        
        // Common SLA presets
        public static final SlaRequirements REAL_TIME = new SlaRequirements(100, "Real-time (≤100ms)");
        public static final SlaRequirements INTERACTIVE = new SlaRequirements(300, "Interactive (≤300ms)");
        public static final SlaRequirements WEB_STANDARD = new SlaRequirements(1000, "Web Standard (≤1s)");
        public static final SlaRequirements BATCH_PROCESSING = new SlaRequirements(5000, "Batch Processing (≤5s)");
    }
    
    /**
     * Result of SLA check
     */
    public static class SlaCheckResult {
        private final boolean meetsRequirement;
        private final long actualResponseTimeMs;
        private final long requiredResponseTimeMs;
        private final PerformanceCategory category;
        
        public SlaCheckResult(boolean meetsRequirement, long actualResponseTimeMs, long requiredResponseTimeMs, PerformanceCategory category) {
            this.meetsRequirement = meetsRequirement;
            this.actualResponseTimeMs = actualResponseTimeMs;
            this.requiredResponseTimeMs = requiredResponseTimeMs;
            this.category = category;
        }
        
        public boolean meetsRequirement() {
            return meetsRequirement;
        }
        
        public long getActualResponseTimeMs() {
            return actualResponseTimeMs;
        }
        
        public long getRequiredResponseTimeMs() {
            return requiredResponseTimeMs;
        }
        
        public PerformanceCategory getCategory() {
            return category;
        }
        
        @Override
        public String toString() {
            return String.format("SLA Check: %s - Actual: %s, Required: %s, Category: %s",
                    meetsRequirement ? "PASSED" : "FAILED",
                    formatResponseTime(actualResponseTimeMs),
                    formatResponseTime(requiredResponseTimeMs),
                    category);
        }
    }
}