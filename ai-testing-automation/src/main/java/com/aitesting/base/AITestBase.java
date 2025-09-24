package com.aitesting.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.CompletionRequest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * AI Test Base Class
 * 
 * This base class provides common functionality for all AI-enhanced tests including:
 * - AI service initialization
 * - WebDriver setup and management
 * - Configuration loading
 * - Common AI operations
 * - Test data management
 * - Reporting utilities
 */
public abstract class AITestBase {
    
    protected static final Logger logger = LoggerFactory.getLogger(AITestBase.class);
    
    // AI Services
    protected OpenAiService openAiService;
    protected ObjectMapper objectMapper;
    
    // WebDriver
    protected WebDriver driver;
    
    // Configuration
    protected Properties config;
    
    // Test Data
    protected TestDataManager testDataManager;
    
    @BeforeClass
    public void setUpClass() {
        try {
            // Load configuration
            loadConfiguration();
            
            // Initialize AI services
            initializeAIServices();
            
            // Initialize test data manager
            testDataManager = new TestDataManager(openAiService);
            
            logger.info("AI Test Base setup completed for class: {}", this.getClass().getSimpleName());
            
        } catch (Exception e) {
            logger.error("Error in AI Test Base setup", e);
            throw new RuntimeException("AI Test Base setup failed", e);
        }
    }
    
    @AfterClass
    public void tearDownClass() {
        try {
            // Cleanup resources
            if (driver != null) {
                driver.quit();
            }
            
            logger.info("AI Test Base cleanup completed for class: {}", this.getClass().getSimpleName());
            
        } catch (Exception e) {
            logger.error("Error in AI Test Base cleanup", e);
        }
    }
    
    @BeforeMethod
    public void setUpMethod() {
        try {
            // Initialize WebDriver if needed
            if (needsWebDriver()) {
                initializeWebDriver();
            }
            
            logger.debug("AI Test Base method setup completed");
            
        } catch (Exception e) {
            logger.error("Error in AI Test Base method setup", e);
            throw new RuntimeException("AI Test Base method setup failed", e);
        }
    }
    
    @AfterMethod
    public void tearDownMethod() {
        try {
            // Cleanup method-specific resources
            if (driver != null && needsWebDriver()) {
                // Take screenshot on failure
                if (hasTestFailure()) {
                    takeScreenshot("test_failure");
                }
            }
            
            logger.debug("AI Test Base method cleanup completed");
            
        } catch (Exception e) {
            logger.error("Error in AI Test Base method cleanup", e);
        }
    }
    
    /**
     * Load configuration from application.properties
     */
    protected void loadConfiguration() {
        try {
            config = new Properties();
            InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties");
            
            if (input != null) {
                config.load(input);
                logger.info("Configuration loaded successfully");
            } else {
                logger.warn("Configuration file not found, using default values");
                loadDefaultConfiguration();
            }
            
        } catch (IOException e) {
            logger.error("Error loading configuration", e);
            loadDefaultConfiguration();
        }
    }
    
    /**
     * Load default configuration when file is not available
     */
    protected void loadDefaultConfiguration() {
        config = new Properties();
        config.setProperty("openai.api.key", "your-openai-api-key-here");
        config.setProperty("openai.model", "gpt-3.5-turbo");
        config.setProperty("openai.max.tokens", "2000");
        config.setProperty("openai.temperature", "0.7");
        config.setProperty("selenium.browser", "chrome");
        config.setProperty("selenium.headless", "true");
        config.setProperty("selenium.implicit.wait", "10");
        config.setProperty("selenium.explicit.wait", "20");
    }
    
    /**
     * Initialize AI services
     */
    protected void initializeAIServices() {
        try {
            // Initialize OpenAI service
            String apiKey = System.getProperty("openai.api.key", 
                config.getProperty("openai.api.key"));
            
            if (apiKey != null && !apiKey.equals("your-openai-api-key-here")) {
                openAiService = new OpenAiService(apiKey);
                logger.info("OpenAI service initialized successfully");
            } else {
                logger.warn("OpenAI API key not set, AI features will be limited");
            }
            
            // Initialize ObjectMapper
            objectMapper = new ObjectMapper();
            
        } catch (Exception e) {
            logger.error("Error initializing AI services", e);
            throw new RuntimeException("AI services initialization failed", e);
        }
    }
    
    /**
     * Initialize WebDriver
     */
    protected void initializeWebDriver() {
        try {
            ChromeOptions options = new ChromeOptions();
            
            // Configure Chrome options
            if (Boolean.parseBoolean(config.getProperty("selenium.headless", "true"))) {
                options.addArguments("--headless");
            }
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
            
            // Initialize driver
            driver = new ChromeDriver(options);
            
            // Set timeouts
            int implicitWait = Integer.parseInt(config.getProperty("selenium.implicit.wait", "10"));
            driver.manage().timeouts().implicitlyWait(implicitWait, TimeUnit.SECONDS);
            
            logger.info("WebDriver initialized successfully");
            
        } catch (Exception e) {
            logger.error("Error initializing WebDriver", e);
            throw new RuntimeException("WebDriver initialization failed", e);
        }
    }
    
    /**
     * Generate AI response using OpenAI
     */
    protected String generateAIResponse(String prompt) {
        if (openAiService == null) {
            logger.warn("OpenAI service not available, returning mock response");
            return generateMockResponse(prompt);
        }
        
        try {
            CompletionRequest completionRequest = CompletionRequest.builder()
                    .model(config.getProperty("openai.model", "gpt-3.5-turbo"))
                    .prompt(prompt)
                    .maxTokens(Integer.parseInt(config.getProperty("openai.max.tokens", "2000")))
                    .temperature(Double.parseDouble(config.getProperty("openai.temperature", "0.7")))
                    .build();
            
            return openAiService.createCompletion(completionRequest)
                    .getChoices()
                    .get(0)
                    .getText();
                    
        } catch (Exception e) {
            logger.error("Error generating AI response", e);
            return generateMockResponse(prompt);
        }
    }
    
    /**
     * Generate mock response when AI service is not available
     */
    protected String generateMockResponse(String prompt) {
        // Generate mock response based on prompt content
        if (prompt.toLowerCase().contains("test case")) {
            return """
                Mock Test Cases:
                1. Test valid user input
                2. Test invalid user input
                3. Test boundary conditions
                4. Test error handling
                """;
        } else if (prompt.toLowerCase().contains("performance")) {
            return """
                Mock Performance Analysis:
                - Response time: 200ms
                - Throughput: 1000 requests/second
                - Memory usage: 512MB
                - CPU usage: 60%
                """;
        } else if (prompt.toLowerCase().contains("security")) {
            return """
                Mock Security Analysis:
                - No critical vulnerabilities found
                - 2 medium risk issues identified
                - Recommendations: Update dependencies
                """;
        } else {
            return "Mock AI response for: " + prompt.substring(0, Math.min(50, prompt.length()));
        }
    }
    
    /**
     * Take screenshot
     */
    protected void takeScreenshot(String name) {
        try {
            if (driver != null) {
                // Implementation would take screenshot and save it
                logger.info("Screenshot taken: {}", name);
            }
        } catch (Exception e) {
            logger.error("Error taking screenshot", e);
        }
    }
    
    /**
     * Check if test needs WebDriver
     */
    protected boolean needsWebDriver() {
        // Override in subclasses if WebDriver is not needed
        return true;
    }
    
    /**
     * Check if test has failure
     */
    protected boolean hasTestFailure() {
        // Implementation would check test status
        return false;
    }
    
    /**
     * Get configuration value
     */
    protected String getConfigValue(String key, String defaultValue) {
        return config.getProperty(key, defaultValue);
    }
    
    /**
     * Get configuration value as integer
     */
    protected int getConfigIntValue(String key, int defaultValue) {
        try {
            return Integer.parseInt(config.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Get configuration value as boolean
     */
    protected boolean getConfigBooleanValue(String key, boolean defaultValue) {
        return Boolean.parseBoolean(config.getProperty(key, String.valueOf(defaultValue)));
    }
    
    /**
     * Log test step
     */
    protected void logTestStep(String step) {
        logger.info("Test Step: {}", step);
    }
    
    /**
     * Log test result
     */
    protected void logTestResult(String result) {
        logger.info("Test Result: {}", result);
    }
    
    /**
     * Wait for specified duration
     */
    protected void waitFor(int seconds) {
        try {
            Thread.sleep(seconds * 1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Wait interrupted");
        }
    }
    
    /**
     * Generate test data using AI
     */
    protected String generateTestData(String dataType, String requirements) {
        String prompt = String.format("""
            Generate test data for:
            - Data Type: %s
            - Requirements: %s
            
            Provide realistic test data in JSON format.
            """, dataType, requirements);
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Analyze test results using AI
     */
    protected String analyzeTestResults(String results) {
        String prompt = String.format("""
            Analyze the following test results:
            
            Results: %s
            
            Provide:
            1. Summary of results
            2. Key findings
            3. Recommendations
            4. Next steps
            """, results);
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate test report using AI
     */
    protected String generateTestReport(String testData) {
        String prompt = String.format("""
            Generate a comprehensive test report from:
            
            Test Data: %s
            
            Include:
            1. Executive summary
            2. Test execution summary
            3. Results analysis
            4. Recommendations
            5. Risk assessment
            """, testData);
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Test Data Manager inner class
     */
    protected static class TestDataManager {
        private OpenAiService openAiService;
        
        public TestDataManager(OpenAiService openAiService) {
            this.openAiService = openAiService;
        }
        
        public String generateUserData() {
            return """
                {
                    "username": "testuser",
                    "email": "test@example.com",
                    "password": "TestPass123!",
                    "firstName": "Test",
                    "lastName": "User"
                }
                """;
        }
        
        public String generateProductData() {
            return """
                {
                    "name": "Test Product",
                    "price": 99.99,
                    "description": "Test product description",
                    "category": "Electronics",
                    "stock": 100
                }
                """;
        }
        
        public String generateOrderData() {
            return """
                {
                    "orderId": "ORD-001",
                    "customerId": "CUST-001",
                    "items": [
                        {
                            "productId": "PROD-001",
                            "quantity": 2,
                            "price": 99.99
                        }
                    ],
                    "totalAmount": 199.98,
                    "status": "PENDING"
                }
                """;
        }
    }
}
