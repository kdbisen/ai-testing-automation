package com.aitesting.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * AI Test Configuration
 * 
 * This class manages configuration for AI-enhanced testing including:
 * - AI service configurations
 * - Test execution settings
 * - Performance parameters
 * - Security settings
 * - Reporting configurations
 * - Environment-specific settings
 */
public class AITestConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(AITestConfig.class);
    private static AITestConfig instance;
    private Properties config;
    
    private AITestConfig() {
        loadConfiguration();
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized AITestConfig getInstance() {
        if (instance == null) {
            instance = new AITestConfig();
        }
        return instance;
    }
    
    /**
     * Load configuration from application.properties
     */
    private void loadConfiguration() {
        config = new Properties();
        
        try {
            InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties");
            
            if (input != null) {
                config.load(input);
                logger.info("Configuration loaded from application.properties");
            } else {
                logger.warn("application.properties not found, loading default configuration");
                loadDefaultConfiguration();
            }
            
        } catch (IOException e) {
            logger.error("Error loading configuration", e);
            loadDefaultConfiguration();
        }
    }
    
    /**
     * Load default configuration
     */
    private void loadDefaultConfiguration() {
        // AI Service Configuration
        config.setProperty("openai.api.key", "your-openai-api-key-here");
        config.setProperty("openai.model", "gpt-3.5-turbo");
        config.setProperty("openai.max.tokens", "2000");
        config.setProperty("openai.temperature", "0.7");
        config.setProperty("openai.timeout", "60");
        
        config.setProperty("claude.api.key", "your-claude-api-key-here");
        config.setProperty("claude.model", "claude-3-sonnet-20240229");
        config.setProperty("claude.max.tokens", "2000");
        config.setProperty("claude.temperature", "0.7");
        
        // Selenium Configuration
        config.setProperty("selenium.browser", "chrome");
        config.setProperty("selenium.headless", "true");
        config.setProperty("selenium.implicit.wait", "10");
        config.setProperty("selenium.explicit.wait", "20");
        config.setProperty("selenium.page.load.timeout", "30");
        config.setProperty("selenium.script.timeout", "30");
        
        // WebDriver Configuration
        config.setProperty("webdriver.chrome.driver", "");
        config.setProperty("webdriver.chrome.options", "--headless,--no-sandbox,--disable-dev-shm-usage");
        config.setProperty("webdriver.firefox.driver", "");
        config.setProperty("webdriver.edge.driver", "");
        
        // Test Configuration
        config.setProperty("test.parallel", "true");
        config.setProperty("test.thread.count", "5");
        config.setProperty("test.retry.count", "3");
        config.setProperty("test.timeout", "300");
        config.setProperty("test.screenshot.on.failure", "true");
        config.setProperty("test.screenshot.path", "./target/screenshots");
        
        // Performance Testing Configuration
        config.setProperty("performance.test.duration", "300");
        config.setProperty("performance.test.users", "100");
        config.setProperty("performance.test.ramp.up", "60");
        config.setProperty("performance.test.ramp.down", "30");
        config.setProperty("performance.test.think.time", "1");
        config.setProperty("performance.test.loop.count", "1");
        
        // Security Testing Configuration
        config.setProperty("security.test.scan.depth", "5");
        config.setProperty("security.test.timeout", "60");
        config.setProperty("security.test.threads", "10");
        config.setProperty("security.test.owasp.enabled", "true");
        config.setProperty("security.test.penetration.enabled", "false");
        
        // API Testing Configuration
        config.setProperty("api.test.base.url", "https://api.example.com");
        config.setProperty("api.test.timeout", "30");
        config.setProperty("api.test.retry.count", "3");
        config.setProperty("api.test.connection.timeout", "10");
        config.setProperty("api.test.read.timeout", "30");
        
        // Reporting Configuration
        config.setProperty("report.type", "extent");
        config.setProperty("report.title", "AI Testing Automation Report");
        config.setProperty("report.theme", "standard");
        config.setProperty("report.screenshots", "true");
        config.setProperty("report.video.recording", "false");
        config.setProperty("report.path", "./target/reports");
        
        // Logging Configuration
        config.setProperty("logging.level.com.aitesting", "DEBUG");
        config.setProperty("logging.level.org.openqa.selenium", "INFO");
        config.setProperty("logging.level.org.testng", "INFO");
        config.setProperty("logging.pattern", "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n");
        config.setProperty("logging.file.path", "./target/logs");
        
        // Database Configuration
        config.setProperty("database.url", "jdbc:h2:mem:testdb");
        config.setProperty("database.username", "sa");
        config.setProperty("database.password", "");
        config.setProperty("database.driver", "org.h2.Driver");
        config.setProperty("database.pool.size", "10");
        
        // Email Configuration
        config.setProperty("email.enabled", "false");
        config.setProperty("email.smtp.host", "");
        config.setProperty("email.smtp.port", "587");
        config.setProperty("email.username", "");
        config.setProperty("email.password", "");
        config.setProperty("email.recipients", "");
        config.setProperty("email.subject", "AI Testing Report");
        
        // Slack Configuration
        config.setProperty("slack.enabled", "false");
        config.setProperty("slack.webhook.url", "");
        config.setProperty("slack.channel", "#testing");
        config.setProperty("slack.username", "AI Testing Bot");
        
        // Test Data Configuration
        config.setProperty("test.data.generation.enabled", "true");
        config.setProperty("test.data.cache.enabled", "true");
        config.setProperty("test.data.cleanup.enabled", "true");
        config.setProperty("test.data.path", "./src/test/resources/testdata");
        
        // AI Model Configuration
        config.setProperty("ai.model.cache.enabled", "true");
        config.setProperty("ai.model.cache.size", "1000");
        config.setProperty("ai.model.retry.count", "3");
        config.setProperty("ai.model.timeout", "60");
        config.setProperty("ai.model.fallback.enabled", "true");
        
        // Self-Healing Configuration
        config.setProperty("self.healing.enabled", "true");
        config.setProperty("self.healing.max.attempts", "5");
        config.setProperty("self.healing.learning.enabled", "true");
        config.setProperty("self.healing.cache.size", "500");
        config.setProperty("self.healing.timeout", "30");
        
        // Visual Testing Configuration
        config.setProperty("visual.testing.enabled", "true");
        config.setProperty("visual.testing.threshold", "0.1");
        config.setProperty("visual.testing.ignore.areas", "true");
        config.setProperty("visual.testing.full.page", "true");
        config.setProperty("visual.testing.baseline.path", "./target/visual-baselines");
        
        // Mobile Testing Configuration
        config.setProperty("mobile.testing.enabled", "false");
        config.setProperty("mobile.platform", "android");
        config.setProperty("mobile.device", "emulator");
        config.setProperty("mobile.app.path", "");
        config.setProperty("mobile.appium.server.url", "http://localhost:4723");
        
        // Accessibility Testing Configuration
        config.setProperty("accessibility.testing.enabled", "true");
        config.setProperty("accessibility.standards", "WCAG2.1");
        config.setProperty("accessibility.level", "AA");
        config.setProperty("accessibility.engine", "axe");
        config.setProperty("accessibility.report.path", "./target/accessibility-reports");
        
        // Load Testing Configuration
        config.setProperty("load.testing.enabled", "false");
        config.setProperty("load.testing.tool", "jmeter");
        config.setProperty("load.testing.scenarios", "default");
        config.setProperty("load.testing.results.path", "./target/load-test-results");
        config.setProperty("load.testing.jmeter.path", "/usr/local/bin/jmeter");
        
        // Environment Configuration
        config.setProperty("environment", "dev");
        config.setProperty("environment.url", "https://dev.example.com");
        config.setProperty("environment.credentials", "");
        config.setProperty("environment.timeout", "30");
        
        // Feature Flags
        config.setProperty("feature.ai.test.generation", "true");
        config.setProperty("feature.ai.analysis", "true");
        config.setProperty("feature.self.healing", "true");
        config.setProperty("feature.visual.testing", "true");
        config.setProperty("feature.performance.prediction", "true");
        config.setProperty("feature.security.scanning", "true");
        config.setProperty("feature.mobile.testing", "false");
        config.setProperty("feature.load.testing", "false");
        
        logger.info("Default configuration loaded");
    }
    
    /**
     * Get configuration value
     */
    public String getProperty(String key) {
        return config.getProperty(key);
    }
    
    /**
     * Get configuration value with default
     */
    public String getProperty(String key, String defaultValue) {
        return config.getProperty(key, defaultValue);
    }
    
    /**
     * Get configuration value as integer
     */
    public int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(config.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for key: {}, using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Get configuration value as long
     */
    public long getLongProperty(String key, long defaultValue) {
        try {
            return Long.parseLong(config.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            logger.warn("Invalid long value for key: {}, using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Get configuration value as boolean
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        return Boolean.parseBoolean(config.getProperty(key, String.valueOf(defaultValue)));
    }
    
    /**
     * Get configuration value as double
     */
    public double getDoubleProperty(String key, double defaultValue) {
        try {
            return Double.parseDouble(config.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            logger.warn("Invalid double value for key: {}, using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Set configuration value
     */
    public void setProperty(String key, String value) {
        config.setProperty(key, value);
    }
    
    /**
     * Check if feature is enabled
     */
    public boolean isFeatureEnabled(String featureName) {
        return getBooleanProperty("feature." + featureName, false);
    }
    
    /**
     * Get AI service configuration
     */
    public AIServiceConfig getAIServiceConfig() {
        return new AIServiceConfig(
            getProperty("openai.api.key"),
            getProperty("openai.model", "gpt-3.5-turbo"),
            getIntProperty("openai.max.tokens", 2000),
            getDoubleProperty("openai.temperature", 0.7),
            getIntProperty("openai.timeout", 60)
        );
    }
    
    /**
     * Get Selenium configuration
     */
    public SeleniumConfig getSeleniumConfig() {
        return new SeleniumConfig(
            getProperty("selenium.browser", "chrome"),
            getBooleanProperty("selenium.headless", true),
            getIntProperty("selenium.implicit.wait", 10),
            getIntProperty("selenium.explicit.wait", 20),
            getIntProperty("selenium.page.load.timeout", 30)
        );
    }
    
    /**
     * Get test execution configuration
     */
    public TestExecutionConfig getTestExecutionConfig() {
        return new TestExecutionConfig(
            getBooleanProperty("test.parallel", true),
            getIntProperty("test.thread.count", 5),
            getIntProperty("test.retry.count", 3),
            getIntProperty("test.timeout", 300),
            getBooleanProperty("test.screenshot.on.failure", true)
        );
    }
    
    /**
     * Get performance testing configuration
     */
    public PerformanceTestConfig getPerformanceTestConfig() {
        return new PerformanceTestConfig(
            getIntProperty("performance.test.duration", 300),
            getIntProperty("performance.test.users", 100),
            getIntProperty("performance.test.ramp.up", 60),
            getIntProperty("performance.test.ramp.down", 30),
            getIntProperty("performance.test.think.time", 1)
        );
    }
    
    /**
     * Get security testing configuration
     */
    public SecurityTestConfig getSecurityTestConfig() {
        return new SecurityTestConfig(
            getIntProperty("security.test.scan.depth", 5),
            getIntProperty("security.test.timeout", 60),
            getIntProperty("security.test.threads", 10),
            getBooleanProperty("security.test.owasp.enabled", true),
            getBooleanProperty("security.test.penetration.enabled", false)
        );
    }
    
    /**
     * Get reporting configuration
     */
    public ReportingConfig getReportingConfig() {
        return new ReportingConfig(
            getProperty("report.type", "extent"),
            getProperty("report.title", "AI Testing Automation Report"),
            getProperty("report.theme", "standard"),
            getBooleanProperty("report.screenshots", true),
            getProperty("report.path", "./target/reports")
        );
    }
    
    // Configuration data classes
    public static class AIServiceConfig {
        private final String apiKey;
        private final String model;
        private final int maxTokens;
        private final double temperature;
        private final int timeout;
        
        public AIServiceConfig(String apiKey, String model, int maxTokens, double temperature, int timeout) {
            this.apiKey = apiKey;
            this.model = model;
            this.maxTokens = maxTokens;
            this.temperature = temperature;
            this.timeout = timeout;
        }
        
        public String getApiKey() { return apiKey; }
        public String getModel() { return model; }
        public int getMaxTokens() { return maxTokens; }
        public double getTemperature() { return temperature; }
        public int getTimeout() { return timeout; }
    }
    
    public static class SeleniumConfig {
        private final String browser;
        private final boolean headless;
        private final int implicitWait;
        private final int explicitWait;
        private final int pageLoadTimeout;
        
        public SeleniumConfig(String browser, boolean headless, int implicitWait, int explicitWait, int pageLoadTimeout) {
            this.browser = browser;
            this.headless = headless;
            this.implicitWait = implicitWait;
            this.explicitWait = explicitWait;
            this.pageLoadTimeout = pageLoadTimeout;
        }
        
        public String getBrowser() { return browser; }
        public boolean isHeadless() { return headless; }
        public int getImplicitWait() { return implicitWait; }
        public int getExplicitWait() { return explicitWait; }
        public int getPageLoadTimeout() { return pageLoadTimeout; }
    }
    
    public static class TestExecutionConfig {
        private final boolean parallel;
        private final int threadCount;
        private final int retryCount;
        private final int timeout;
        private final boolean screenshotOnFailure;
        
        public TestExecutionConfig(boolean parallel, int threadCount, int retryCount, int timeout, boolean screenshotOnFailure) {
            this.parallel = parallel;
            this.threadCount = threadCount;
            this.retryCount = retryCount;
            this.timeout = timeout;
            this.screenshotOnFailure = screenshotOnFailure;
        }
        
        public boolean isParallel() { return parallel; }
        public int getThreadCount() { return threadCount; }
        public int getRetryCount() { return retryCount; }
        public int getTimeout() { return timeout; }
        public boolean isScreenshotOnFailure() { return screenshotOnFailure; }
    }
    
    public static class PerformanceTestConfig {
        private final int duration;
        private final int users;
        private final int rampUp;
        private final int rampDown;
        private final int thinkTime;
        
        public PerformanceTestConfig(int duration, int users, int rampUp, int rampDown, int thinkTime) {
            this.duration = duration;
            this.users = users;
            this.rampUp = rampUp;
            this.rampDown = rampDown;
            this.thinkTime = thinkTime;
        }
        
        public int getDuration() { return duration; }
        public int getUsers() { return users; }
        public int getRampUp() { return rampUp; }
        public int getRampDown() { return rampDown; }
        public int getThinkTime() { return thinkTime; }
    }
    
    public static class SecurityTestConfig {
        private final int scanDepth;
        private final int timeout;
        private final int threads;
        private final boolean owaspEnabled;
        private final boolean penetrationEnabled;
        
        public SecurityTestConfig(int scanDepth, int timeout, int threads, boolean owaspEnabled, boolean penetrationEnabled) {
            this.scanDepth = scanDepth;
            this.timeout = timeout;
            this.threads = threads;
            this.owaspEnabled = owaspEnabled;
            this.penetrationEnabled = penetrationEnabled;
        }
        
        public int getScanDepth() { return scanDepth; }
        public int getTimeout() { return timeout; }
        public int getThreads() { return threads; }
        public boolean isOwaspEnabled() { return owaspEnabled; }
        public boolean isPenetrationEnabled() { return penetrationEnabled; }
    }
    
    public static class ReportingConfig {
        private final String type;
        private final String title;
        private final String theme;
        private final boolean screenshots;
        private final String path;
        
        public ReportingConfig(String type, String title, String theme, boolean screenshots, String path) {
            this.type = type;
            this.title = title;
            this.theme = theme;
            this.screenshots = screenshots;
            this.path = path;
        }
        
        public String getType() { return type; }
        public String getTitle() { return title; }
        public String getTheme() { return theme; }
        public boolean isScreenshots() { return screenshots; }
        public String getPath() { return path; }
    }
}
