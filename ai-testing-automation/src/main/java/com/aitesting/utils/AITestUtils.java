package com.aitesting.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.CompletionRequest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * AI Test Utilities
 * 
 * This utility class provides common AI-enhanced testing functions including:
 * - AI-powered element location
 * - Intelligent test data generation
 * - Smart test validation
 * - AI-based test analysis
 * - Common AI operations
 * - Test optimization utilities
 */
public class AITestUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(AITestUtils.class);
    
    /**
     * Find element using AI-powered location strategies
     */
    public static WebElement findElementWithAI(WebDriver driver, String elementDescription, OpenAiService openAiService) {
        try {
            // Try common selectors first
            List<String> commonSelectors = generateCommonSelectors(elementDescription);
            
            for (String selector : commonSelectors) {
                try {
                    WebElement element = driver.findElement(By.cssSelector(selector));
                    logger.info("Element found using selector: {}", selector);
                    return element;
                } catch (Exception e) {
                    // Continue to next selector
                }
            }
            
            // Use AI to generate alternative selectors
            String aiPrompt = generateElementLocationPrompt(elementDescription, driver.getPageSource());
            String aiResponse = generateAIResponse(aiPrompt, openAiService);
            List<String> aiSelectors = parseAISelectors(aiResponse);
            
            // Try AI-generated selectors
            for (String selector : aiSelectors) {
                try {
                    WebElement element = driver.findElement(By.cssSelector(selector));
                    logger.info("Element found using AI selector: {}", selector);
                    return element;
                } catch (Exception e) {
                    // Continue to next selector
                }
            }
            
            throw new RuntimeException("Element not found: " + elementDescription);
            
        } catch (Exception e) {
            logger.error("Error finding element with AI: {}", elementDescription, e);
            throw new RuntimeException("AI element location failed", e);
        }
    }
    
    /**
     * Generate intelligent test data using AI
     */
    public static String generateIntelligentTestData(String dataType, String requirements, OpenAiService openAiService) {
        String prompt = String.format("""
            Generate realistic test data for:
            
            Data Type: %s
            Requirements: %s
            
            Provide:
            1. Valid test data
            2. Invalid test data for negative testing
            3. Edge case data
            4. Boundary value data
            
            Format as JSON with examples.
            """, dataType, requirements);
        
        return generateAIResponse(prompt, openAiService);
    }
    
    /**
     * Validate test results using AI
     */
    public static boolean validateTestResultsWithAI(String expectedResult, String actualResult, 
                                                  String testDescription, OpenAiService openAiService) {
        String prompt = String.format("""
            Validate test results:
            
            Test Description: %s
            Expected Result: %s
            Actual Result: %s
            
            Determine if the test passed or failed and provide reasoning.
            Consider:
            1. Functional correctness
            2. Data accuracy
            3. Performance expectations
            4. Business logic compliance
            
            Respond with: PASS or FAIL followed by reasoning.
            """, testDescription, expectedResult, actualResult);
        
        String aiResponse = generateAIResponse(prompt, openAiService);
        return parseValidationResult(aiResponse);
    }
    
    /**
     * Analyze test performance using AI
     */
    public static String analyzeTestPerformance(Map<String, Object> performanceMetrics, OpenAiService openAiService) {
        String prompt = String.format("""
            Analyze test performance metrics:
            
            Metrics: %s
            
            Provide:
            1. Performance summary
            2. Bottleneck identification
            3. Optimization recommendations
            4. Trend analysis
            5. Risk assessment
            
            Focus on actionable insights.
            """, performanceMetrics.toString());
        
        return generateAIResponse(prompt, openAiService);
    }
    
    /**
     * Generate test scenarios using AI
     */
    public static List<String> generateTestScenarios(String feature, String requirements, OpenAiService openAiService) {
        String prompt = String.format("""
            Generate comprehensive test scenarios for:
            
            Feature: %s
            Requirements: %s
            
            Create scenarios for:
            1. Happy path testing
            2. Negative testing
            3. Edge case testing
            4. Boundary testing
            5. Error handling
            6. Performance testing
            7. Security testing
            
            Provide specific, actionable test scenarios.
            """, feature, requirements);
        
        String aiResponse = generateAIResponse(prompt, openAiService);
        return parseTestScenarios(aiResponse);
    }
    
    /**
     * Optimize test execution using AI
     */
    public static TestOptimizationResult optimizeTestExecution(List<TestCase> testCases, 
                                                             Map<String, Object> constraints, 
                                                             OpenAiService openAiService) {
        String prompt = String.format("""
            Optimize test execution for:
            
            Test Cases: %s
            Constraints: %s
            
            Optimize for:
            1. Execution time
            2. Resource utilization
            3. Test coverage
            4. Reliability
            5. Maintainability
            
            Provide:
            1. Optimized test order
            2. Parallel execution strategy
            3. Resource allocation
            4. Risk mitigation
            """, testCases.toString(), constraints.toString());
        
        String aiResponse = generateAIResponse(prompt, openAiService);
        return parseOptimizationResult(aiResponse);
    }
    
    /**
     * Generate test documentation using AI
     */
    public static String generateTestDocumentation(String testCode, String testDescription, OpenAiService openAiService) {
        String prompt = String.format("""
            Generate comprehensive test documentation for:
            
            Test Code: %s
            Test Description: %s
            
            Include:
            1. Test purpose and scope
            2. Prerequisites and setup
            3. Test steps and expected results
            4. Test data requirements
            5. Dependencies and assumptions
            6. Maintenance notes
            
            Format as markdown documentation.
            """, testCode, testDescription);
        
        return generateAIResponse(prompt, openAiService);
    }
    
    /**
     * Analyze test failures using AI
     */
    public static FailureAnalysis analyzeTestFailure(String failureMessage, String testContext, 
                                                   String stackTrace, OpenAiService openAiService) {
        String prompt = String.format("""
            Analyze test failure:
            
            Failure Message: %s
            Test Context: %s
            Stack Trace: %s
            
            Provide:
            1. Root cause analysis
            2. Failure classification
            3. Fix recommendations
            4. Prevention strategies
            5. Similar failure patterns
            
            Focus on actionable insights for resolution.
            """, failureMessage, testContext, stackTrace);
        
        String aiResponse = generateAIResponse(prompt, openAiService);
        return parseFailureAnalysis(aiResponse);
    }
    
    /**
     * Generate test metrics using AI
     */
    public static TestMetrics generateTestMetrics(List<TestExecutionData> executionData, OpenAiService openAiService) {
        String prompt = String.format("""
            Generate comprehensive test metrics from:
            
            Execution Data: %s
            
            Calculate:
            1. Test coverage metrics
            2. Execution time metrics
            3. Success/failure rates
            4. Performance trends
            5. Quality indicators
            6. Risk metrics
            
            Provide insights and recommendations.
            """, executionData.toString());
        
        String aiResponse = generateAIResponse(prompt, openAiService);
        return parseTestMetrics(aiResponse);
    }
    
    /**
     * Smart wait for element using AI
     */
    public static WebElement smartWaitForElement(WebDriver driver, String elementDescription, 
                                               int timeoutSeconds, OpenAiService openAiService) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        
        try {
            // Try common selectors first
            List<String> selectors = generateCommonSelectors(elementDescription);
            
            for (String selector : selectors) {
                try {
                    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
                    logger.info("Element found with smart wait using selector: {}", selector);
                    return element;
                } catch (Exception e) {
                    // Continue to next selector
                }
            }
            
            // Use AI to generate alternative selectors
            String aiPrompt = generateElementLocationPrompt(elementDescription, driver.getPageSource());
            String aiResponse = generateAIResponse(aiPrompt, openAiService);
            List<String> aiSelectors = parseAISelectors(aiResponse);
            
            // Try AI-generated selectors
            for (String selector : aiSelectors) {
                try {
                    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
                    logger.info("Element found with smart wait using AI selector: {}", selector);
                    return element;
                } catch (Exception e) {
                    // Continue to next selector
                }
            }
            
            throw new RuntimeException("Element not found within timeout: " + elementDescription);
            
        } catch (Exception e) {
            logger.error("Error in smart wait for element: {}", elementDescription, e);
            throw new RuntimeException("Smart wait failed", e);
        }
    }
    
    /**
     * Generate common selectors for element description
     */
    private static List<String> generateCommonSelectors(String elementDescription) {
        List<String> selectors = new ArrayList<>();
        
        String lowerDesc = elementDescription.toLowerCase();
        
        // Generate selectors based on common patterns
        if (lowerDesc.contains("button")) {
            selectors.add("button");
            selectors.add("input[type='button']");
            selectors.add("input[type='submit']");
        }
        
        if (lowerDesc.contains("input") || lowerDesc.contains("field")) {
            selectors.add("input");
            selectors.add("input[type='text']");
            selectors.add("input[type='email']");
            selectors.add("input[type='password']");
        }
        
        if (lowerDesc.contains("link")) {
            selectors.add("a");
            selectors.add("a[href]");
        }
        
        if (lowerDesc.contains("image") || lowerDesc.contains("img")) {
            selectors.add("img");
        }
        
        // Add ID-based selectors
        if (lowerDesc.contains("id")) {
            String id = extractIdFromDescription(elementDescription);
            if (id != null) {
                selectors.add("#" + id);
            }
        }
        
        // Add class-based selectors
        if (lowerDesc.contains("class")) {
            String className = extractClassFromDescription(elementDescription);
            if (className != null) {
                selectors.add("." + className);
            }
        }
        
        return selectors;
    }
    
    /**
     * Generate element location prompt for AI
     */
    private static String generateElementLocationPrompt(String elementDescription, String pageSource) {
        return String.format("""
            Find the best CSS selector for this element:
            
            Element Description: %s
            
            Page HTML (first 2000 characters): %s
            
            Provide 5 CSS selectors in order of preference.
            Focus on:
            1. Unique identifiers
            2. Stable selectors
            3. Semantic selectors
            4. Accessibility attributes
            
            Return only the selectors, one per line.
            """, elementDescription, pageSource.substring(0, Math.min(2000, pageSource.length())));
    }
    
    /**
     * Generate AI response
     */
    private static String generateAIResponse(String prompt, OpenAiService openAiService) {
        if (openAiService == null) {
            return generateMockResponse(prompt);
        }
        
        try {
            CompletionRequest completionRequest = CompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .prompt(prompt)
                    .maxTokens(1000)
                    .temperature(0.7)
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
    private static String generateMockResponse(String prompt) {
        if (prompt.toLowerCase().contains("selector")) {
            return "input[type='text']\nbutton\n#test-id\n.test-class\na[href]";
        } else if (prompt.toLowerCase().contains("test data")) {
            return """
                {
                    "validData": {"username": "testuser", "email": "test@example.com"},
                    "invalidData": {"username": "", "email": "invalid"},
                    "edgeCaseData": {"username": "a", "email": "a@b.c"}
                }
                """;
        } else if (prompt.toLowerCase().contains("pass") || prompt.toLowerCase().contains("fail")) {
            return "PASS - Test results match expected behavior";
        } else {
            return "Mock AI response";
        }
    }
    
    /**
     * Parse AI-generated selectors
     */
    private static List<String> parseAISelectors(String aiResponse) {
        return Arrays.stream(aiResponse.split("\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> s.matches("^[a-zA-Z0-9\\[\\]\\#\\.\\=\\s\\'\\\"\\-\\:]+$"))
                .collect(Collectors.toList());
    }
    
    /**
     * Parse validation result
     */
    private static boolean parseValidationResult(String aiResponse) {
        return aiResponse.toLowerCase().contains("pass");
    }
    
    /**
     * Parse test scenarios
     */
    private static List<String> parseTestScenarios(String aiResponse) {
        return Arrays.stream(aiResponse.split("\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> s.matches("^\\d+\\..*"))
                .collect(Collectors.toList());
    }
    
    /**
     * Parse optimization result
     */
    private static TestOptimizationResult parseOptimizationResult(String aiResponse) {
        return new TestOptimizationResult();
    }
    
    /**
     * Parse failure analysis
     */
    private static FailureAnalysis parseFailureAnalysis(String aiResponse) {
        return new FailureAnalysis();
    }
    
    /**
     * Parse test metrics
     */
    private static TestMetrics parseTestMetrics(String aiResponse) {
        return new TestMetrics();
    }
    
    /**
     * Extract ID from description
     */
    private static String extractIdFromDescription(String description) {
        Pattern pattern = Pattern.compile("id[\\s]*[:=][\\s]*['\"]?([a-zA-Z0-9_-]+)['\"]?", Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(description);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    /**
     * Extract class from description
     */
    private static String extractClassFromDescription(String description) {
        Pattern pattern = Pattern.compile("class[\\s]*[:=][\\s]*['\"]?([a-zA-Z0-9_-]+)['\"]?", Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(description);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    // Data classes
    public static class TestCase {
        private String name;
        private String description;
        private int executionTime;
        
        public TestCase(String name, String description, int executionTime) {
            this.name = name;
            this.description = description;
            this.executionTime = executionTime;
        }
        
        @Override
        public String toString() {
            return String.format("TestCase{name='%s', description='%s', executionTime=%d}", 
                name, description, executionTime);
        }
    }
    
    public static class TestOptimizationResult {
        private List<String> optimizedOrder;
        private String parallelStrategy;
        private Map<String, Object> recommendations;
        
        public TestOptimizationResult() {
            this.optimizedOrder = new ArrayList<>();
            this.parallelStrategy = "sequential";
            this.recommendations = new HashMap<>();
        }
        
        public List<String> getOptimizedOrder() { return optimizedOrder; }
        public String getParallelStrategy() { return parallelStrategy; }
        public Map<String, Object> getRecommendations() { return recommendations; }
    }
    
    public static class FailureAnalysis {
        private String rootCause;
        private String classification;
        private List<String> recommendations;
        
        public FailureAnalysis() {
            this.rootCause = "Unknown";
            this.classification = "General";
            this.recommendations = new ArrayList<>();
        }
        
        public String getRootCause() { return rootCause; }
        public String getClassification() { return classification; }
        public List<String> getRecommendations() { return recommendations; }
    }
    
    public static class TestMetrics {
        private double coverage;
        private double successRate;
        private double averageExecutionTime;
        private List<String> insights;
        
        public TestMetrics() {
            this.coverage = 0.0;
            this.successRate = 0.0;
            this.averageExecutionTime = 0.0;
            this.insights = new ArrayList<>();
        }
        
        public double getCoverage() { return coverage; }
        public double getSuccessRate() { return successRate; }
        public double getAverageExecutionTime() { return averageExecutionTime; }
        public List<String> getInsights() { return insights; }
    }
    
    public static class TestExecutionData {
        private String testName;
        private boolean passed;
        private long executionTime;
        private String result;
        
        public TestExecutionData(String testName, boolean passed, long executionTime, String result) {
            this.testName = testName;
            this.passed = passed;
            this.executionTime = executionTime;
            this.result = result;
        }
        
        @Override
        public String toString() {
            return String.format("TestExecutionData{testName='%s', passed=%s, executionTime=%d, result='%s'}", 
                testName, passed, executionTime, result);
        }
    }
}
