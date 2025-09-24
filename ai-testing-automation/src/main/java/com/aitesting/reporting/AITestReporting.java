package com.aitesting.reporting;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.CompletionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI Test Reporting
 * 
 * This class provides comprehensive AI-enhanced test reporting including:
 * - Intelligent test report generation
 * - AI-powered analysis and insights
 * - Executive summaries
 * - Technical reports
 * - Performance analysis
 * - Security assessment reports
 * - Trend analysis
 * - Recommendations
 */
public class AITestReporting {
    
    private static final Logger logger = LoggerFactory.getLogger(AITestReporting.class);
    private OpenAiService openAiService;
    private ObjectMapper objectMapper;
    private String reportPath;
    
    public AITestReporting(OpenAiService openAiService, String reportPath) {
        this.openAiService = openAiService;
        this.objectMapper = new ObjectMapper();
        this.reportPath = reportPath;
        
        // Create report directory if it doesn't exist
        createReportDirectory();
    }
    
    /**
     * Generate comprehensive test report using AI
     */
    public TestReport generateComprehensiveReport(List<TestExecutionData> executionData, 
                                                 Map<String, Object> testMetrics,
                                                 String reportType) {
        try {
            logger.info("Generating comprehensive AI test report");
            
            // Generate AI analysis
            String aiAnalysis = generateAIAnalysis(executionData, testMetrics, reportType);
            
            // Create test report
            TestReport report = new TestReport();
            report.setReportId(generateReportId());
            report.setReportType(reportType);
            report.setGeneratedAt(LocalDateTime.now());
            report.setExecutionData(executionData);
            report.setTestMetrics(testMetrics);
            report.setAIAnalysis(aiAnalysis);
            
            // Generate report sections
            report.setExecutiveSummary(generateExecutiveSummary(executionData, testMetrics));
            report.setTechnicalSummary(generateTechnicalSummary(executionData, testMetrics));
            report.setPerformanceAnalysis(generatePerformanceAnalysis(testMetrics));
            report.setSecurityAssessment(generateSecurityAssessment(executionData));
            report.setQualityMetrics(generateQualityMetrics(executionData, testMetrics));
            report.setRecommendations(generateRecommendations(executionData, testMetrics));
            report.setTrendAnalysis(generateTrendAnalysis(executionData));
            
            // Save report
            saveReport(report);
            
            logger.info("Comprehensive test report generated successfully: {}", report.getReportId());
            return report;
            
        } catch (Exception e) {
            logger.error("Error generating comprehensive test report", e);
            throw new RuntimeException("Test report generation failed", e);
        }
    }
    
    /**
     * Generate executive summary using AI
     */
    public String generateExecutiveSummary(List<TestExecutionData> executionData, 
                                         Map<String, Object> testMetrics) {
        String prompt = String.format("""
            Generate an executive summary for test execution results:
            
            Execution Data: %s
            Test Metrics: %s
            
            Create a concise executive summary (2-3 paragraphs) that includes:
            1. Overall test execution status
            2. Key performance indicators
            3. Critical issues and risks
            4. Business impact assessment
            5. Strategic recommendations
            
            Use business-friendly language suitable for C-level executives.
            """, executionData.toString(), testMetrics.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate technical summary using AI
     */
    public String generateTechnicalSummary(List<TestExecutionData> executionData, 
                                         Map<String, Object> testMetrics) {
        String prompt = String.format("""
            Generate a technical summary for test execution results:
            
            Execution Data: %s
            Test Metrics: %s
            
            Create a detailed technical summary that includes:
            1. Test execution statistics
            2. Performance metrics analysis
            3. Technical issues identified
            4. System behavior analysis
            5. Technical recommendations
            
            Use technical language suitable for development teams.
            """, executionData.toString(), testMetrics.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate performance analysis using AI
     */
    public String generatePerformanceAnalysis(Map<String, Object> testMetrics) {
        String prompt = String.format("""
            Analyze performance metrics and provide insights:
            
            Performance Metrics: %s
            
            Provide comprehensive performance analysis including:
            1. Response time analysis
            2. Throughput evaluation
            3. Resource utilization assessment
            4. Performance bottlenecks identification
            5. Scalability assessment
            6. Performance optimization recommendations
            
            Focus on actionable insights and specific recommendations.
            """, testMetrics.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate security assessment using AI
     */
    public String generateSecurityAssessment(List<TestExecutionData> executionData) {
        String prompt = String.format("""
            Generate security assessment from test execution data:
            
            Execution Data: %s
            
            Provide security assessment including:
            1. Security test coverage analysis
            2. Vulnerability assessment
            3. Security risk evaluation
            4. Compliance status
            5. Security recommendations
            6. Risk mitigation strategies
            
            Focus on security implications and risk management.
            """, executionData.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate quality metrics using AI
     */
    public String generateQualityMetrics(List<TestExecutionData> executionData, 
                                       Map<String, Object> testMetrics) {
        String prompt = String.format("""
            Generate quality metrics analysis:
            
            Execution Data: %s
            Test Metrics: %s
            
            Provide quality metrics analysis including:
            1. Test coverage analysis
            2. Defect density assessment
            3. Quality trend analysis
            4. Test effectiveness evaluation
            5. Quality gate compliance
            6. Quality improvement recommendations
            
            Focus on quality indicators and improvement opportunities.
            """, executionData.toString(), testMetrics.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate recommendations using AI
     */
    public List<String> generateRecommendations(List<TestExecutionData> executionData, 
                                               Map<String, Object> testMetrics) {
        String prompt = String.format("""
            Generate actionable recommendations based on test results:
            
            Execution Data: %s
            Test Metrics: %s
            
            Provide specific, actionable recommendations for:
            1. Test automation improvement
            2. Performance optimization
            3. Security enhancement
            4. Quality improvement
            5. Process optimization
            6. Resource allocation
            
            Prioritize recommendations by impact and effort required.
            """, executionData.toString(), testMetrics.toString());
        
        String aiResponse = generateAIResponse(prompt);
        return parseRecommendations(aiResponse);
    }
    
    /**
     * Generate trend analysis using AI
     */
    public String generateTrendAnalysis(List<TestExecutionData> executionData) {
        String prompt = String.format("""
            Analyze test execution trends over time:
            
            Execution Data: %s
            
            Provide trend analysis including:
            1. Test execution trends
            2. Performance trend analysis
            3. Quality trend evaluation
            4. Failure pattern analysis
            5. Improvement trajectory
            6. Predictive insights
            
            Focus on patterns, trends, and future predictions.
            """, executionData.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate AI analysis for the report
     */
    private String generateAIAnalysis(List<TestExecutionData> executionData, 
                                    Map<String, Object> testMetrics, 
                                    String reportType) {
        String prompt = String.format("""
            Provide comprehensive AI analysis for %s test report:
            
            Execution Data: %s
            Test Metrics: %s
            
            Provide detailed analysis including:
            1. Overall assessment
            2. Key findings
            3. Pattern recognition
            4. Anomaly detection
            5. Predictive insights
            6. Strategic recommendations
            
            Use data-driven insights and provide actionable recommendations.
            """, reportType, executionData.toString(), testMetrics.toString());
        
        return generateAIResponse(prompt);
    }
    
    /**
     * Generate HTML report
     */
    public String generateHTMLReport(TestReport report) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html>\n");
        html.append("<head>\n");
        html.append("    <title>").append(report.getReportType()).append(" - AI Test Report</title>\n");
        html.append("    <style>\n");
        html.append(getCSSStyles());
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        
        // Header
        html.append("    <header>\n");
        html.append("        <h1>AI Test Report</h1>\n");
        html.append("        <p>Report ID: ").append(report.getReportId()).append("</p>\n");
        html.append("        <p>Generated: ").append(report.getGeneratedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("</p>\n");
        html.append("    </header>\n");
        
        // Executive Summary
        html.append("    <section class='executive-summary'>\n");
        html.append("        <h2>Executive Summary</h2>\n");
        html.append("        <div class='content'>").append(report.getExecutiveSummary()).append("</div>\n");
        html.append("    </section>\n");
        
        // Technical Summary
        html.append("    <section class='technical-summary'>\n");
        html.append("        <h2>Technical Summary</h2>\n");
        html.append("        <div class='content'>").append(report.getTechnicalSummary()).append("</div>\n");
        html.append("    </section>\n");
        
        // Performance Analysis
        html.append("    <section class='performance-analysis'>\n");
        html.append("        <h2>Performance Analysis</h2>\n");
        html.append("        <div class='content'>").append(report.getPerformanceAnalysis()).append("</div>\n");
        html.append("    </section>\n");
        
        // Security Assessment
        html.append("    <section class='security-assessment'>\n");
        html.append("        <h2>Security Assessment</h2>\n");
        html.append("        <div class='content'>").append(report.getSecurityAssessment()).append("</div>\n");
        html.append("    </section>\n");
        
        // Quality Metrics
        html.append("    <section class='quality-metrics'>\n");
        html.append("        <h2>Quality Metrics</h2>\n");
        html.append("        <div class='content'>").append(report.getQualityMetrics()).append("</div>\n");
        html.append("    </section>\n");
        
        // Recommendations
        html.append("    <section class='recommendations'>\n");
        html.append("        <h2>Recommendations</h2>\n");
        html.append("        <ul>\n");
        for (String recommendation : report.getRecommendations()) {
            html.append("            <li>").append(recommendation).append("</li>\n");
        }
        html.append("        </ul>\n");
        html.append("    </section>\n");
        
        // Trend Analysis
        html.append("    <section class='trend-analysis'>\n");
        html.append("        <h2>Trend Analysis</h2>\n");
        html.append("        <div class='content'>").append(report.getTrendAnalysis()).append("</div>\n");
        html.append("    </section>\n");
        
        // AI Analysis
        html.append("    <section class='ai-analysis'>\n");
        html.append("        <h2>AI Analysis</h2>\n");
        html.append("        <div class='content'>").append(report.getAIAnalysis()).append("</div>\n");
        html.append("    </section>\n");
        
        html.append("</body>\n");
        html.append("</html>\n");
        
        return html.toString();
    }
    
    /**
     * Generate JSON report
     */
    public String generateJSONReport(TestReport report) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
        } catch (Exception e) {
            logger.error("Error generating JSON report", e);
            return "{}";
        }
    }
    
    /**
     * Save report to file
     */
    private void saveReport(TestReport report) {
        try {
            // Save HTML report
            String htmlContent = generateHTMLReport(report);
            String htmlFileName = reportPath + "/" + report.getReportId() + ".html";
            saveToFile(htmlFileName, htmlContent);
            
            // Save JSON report
            String jsonContent = generateJSONReport(report);
            String jsonFileName = reportPath + "/" + report.getReportId() + ".json";
            saveToFile(jsonFileName, jsonContent);
            
            logger.info("Report saved: {}", report.getReportId());
            
        } catch (Exception e) {
            logger.error("Error saving report", e);
        }
    }
    
    /**
     * Save content to file
     */
    private void saveToFile(String fileName, String content) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(content);
        }
    }
    
    /**
     * Create report directory
     */
    private void createReportDirectory() {
        File directory = new File(reportPath);
        if (!directory.exists()) {
            directory.mkdirs();
            logger.info("Report directory created: {}", reportPath);
        }
    }
    
    /**
     * Generate report ID
     */
    private String generateReportId() {
        return "AI_REPORT_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }
    
    /**
     * Generate AI response
     */
    private String generateAIResponse(String prompt) {
        if (openAiService == null) {
            return generateMockResponse(prompt);
        }
        
        try {
            CompletionRequest completionRequest = CompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .prompt(prompt)
                    .maxTokens(1500)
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
    private String generateMockResponse(String prompt) {
        if (prompt.toLowerCase().contains("executive")) {
            return "Mock Executive Summary: Test execution completed successfully with 95% pass rate. Key performance indicators show improvement over previous runs. No critical issues identified.";
        } else if (prompt.toLowerCase().contains("technical")) {
            return "Mock Technical Summary: 150 tests executed, 142 passed, 8 failed. Average execution time: 2.5 minutes. Performance metrics within acceptable ranges.";
        } else if (prompt.toLowerCase().contains("performance")) {
            return "Mock Performance Analysis: Response times averaging 200ms, throughput at 1000 requests/second. Memory usage stable at 512MB. No performance bottlenecks identified.";
        } else if (prompt.toLowerCase().contains("security")) {
            return "Mock Security Assessment: Security tests passed with no critical vulnerabilities found. 2 medium-risk issues identified and documented for remediation.";
        } else if (prompt.toLowerCase().contains("quality")) {
            return "Mock Quality Metrics: Test coverage at 85%, defect density at 0.5 per KLOC. Quality trends showing improvement over last 3 iterations.";
        } else if (prompt.toLowerCase().contains("recommendation")) {
            return "Mock Recommendations: 1. Increase test coverage to 90%, 2. Implement performance monitoring, 3. Enhance security testing, 4. Optimize test execution time";
        } else if (prompt.toLowerCase().contains("trend")) {
            return "Mock Trend Analysis: Test execution trends show consistent improvement over time. Performance metrics stable with slight upward trend. Quality indicators improving.";
        } else {
            return "Mock AI Analysis: Comprehensive analysis completed. Key findings indicate overall system health with areas for improvement identified.";
        }
    }
    
    /**
     * Parse recommendations from AI response
     */
    private List<String> parseRecommendations(String aiResponse) {
        return Arrays.stream(aiResponse.split("\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> s.matches("^\\d+\\..*"))
                .collect(Collectors.toList());
    }
    
    /**
     * Get CSS styles for HTML report
     */
    private String getCSSStyles() {
        return """
            body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }
            header { background-color: #2c3e50; color: white; padding: 20px; border-radius: 5px; margin-bottom: 20px; }
            header h1 { margin: 0; }
            section { background-color: white; margin-bottom: 20px; padding: 20px; border-radius: 5px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
            h2 { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px; }
            .content { line-height: 1.6; }
            ul { padding-left: 20px; }
            li { margin-bottom: 5px; }
            .executive-summary { border-left: 4px solid #27ae60; }
            .technical-summary { border-left: 4px solid #3498db; }
            .performance-analysis { border-left: 4px solid #f39c12; }
            .security-assessment { border-left: 4px solid #e74c3c; }
            .quality-metrics { border-left: 4px solid #9b59b6; }
            .recommendations { border-left: 4px solid #1abc9c; }
            .trend-analysis { border-left: 4px solid #34495e; }
            .ai-analysis { border-left: 4px solid #e67e22; }
            """;
    }
    
    // Test Report data class
    public static class TestReport {
        private String reportId;
        private String reportType;
        private LocalDateTime generatedAt;
        private List<TestExecutionData> executionData;
        private Map<String, Object> testMetrics;
        private String executiveSummary;
        private String technicalSummary;
        private String performanceAnalysis;
        private String securityAssessment;
        private String qualityMetrics;
        private List<String> recommendations;
        private String trendAnalysis;
        private String aiAnalysis;
        
        // Getters and setters
        public String getReportId() { return reportId; }
        public void setReportId(String reportId) { this.reportId = reportId; }
        
        public String getReportType() { return reportType; }
        public void setReportType(String reportType) { this.reportType = reportType; }
        
        public LocalDateTime getGeneratedAt() { return generatedAt; }
        public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
        
        public List<TestExecutionData> getExecutionData() { return executionData; }
        public void setExecutionData(List<TestExecutionData> executionData) { this.executionData = executionData; }
        
        public Map<String, Object> getTestMetrics() { return testMetrics; }
        public void setTestMetrics(Map<String, Object> testMetrics) { this.testMetrics = testMetrics; }
        
        public String getExecutiveSummary() { return executiveSummary; }
        public void setExecutiveSummary(String executiveSummary) { this.executiveSummary = executiveSummary; }
        
        public String getTechnicalSummary() { return technicalSummary; }
        public void setTechnicalSummary(String technicalSummary) { this.technicalSummary = technicalSummary; }
        
        public String getPerformanceAnalysis() { return performanceAnalysis; }
        public void setPerformanceAnalysis(String performanceAnalysis) { this.performanceAnalysis = performanceAnalysis; }
        
        public String getSecurityAssessment() { return securityAssessment; }
        public void setSecurityAssessment(String securityAssessment) { this.securityAssessment = securityAssessment; }
        
        public String getQualityMetrics() { return qualityMetrics; }
        public void setQualityMetrics(String qualityMetrics) { this.qualityMetrics = qualityMetrics; }
        
        public List<String> getRecommendations() { return recommendations; }
        public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
        
        public String getTrendAnalysis() { return trendAnalysis; }
        public void setTrendAnalysis(String trendAnalysis) { this.trendAnalysis = trendAnalysis; }
        
        public String getAIAnalysis() { return aiAnalysis; }
        public void setAIAnalysis(String aiAnalysis) { this.aiAnalysis = aiAnalysis; }
    }
    
    // Test Execution Data class
    public static class TestExecutionData {
        private String testName;
        private String testType;
        private boolean passed;
        private long executionTime;
        private String result;
        private LocalDateTime executedAt;
        
        public TestExecutionData(String testName, String testType, boolean passed, long executionTime, String result) {
            this.testName = testName;
            this.testType = testType;
            this.passed = passed;
            this.executionTime = executionTime;
            this.result = result;
            this.executedAt = LocalDateTime.now();
        }
        
        @Override
        public String toString() {
            return String.format("TestExecutionData{testName='%s', testType='%s', passed=%s, executionTime=%d, result='%s'}", 
                testName, testType, passed, executionTime, result);
        }
        
        // Getters and setters
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        
        public String getTestType() { return testType; }
        public void setTestType(String testType) { this.testType = testType; }
        
        public boolean isPassed() { return passed; }
        public void setPassed(boolean passed) { this.passed = passed; }
        
        public long getExecutionTime() { return executionTime; }
        public void setExecutionTime(long executionTime) { this.executionTime = executionTime; }
        
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        
        public LocalDateTime getExecutedAt() { return executedAt; }
        public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
    }
}
