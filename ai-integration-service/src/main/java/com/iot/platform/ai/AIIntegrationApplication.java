package com.iot.platform.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * AI Integration Service Application
 * 
 * This service provides comprehensive AI integration capabilities for the IoT platform including:
 * - OpenAI GPT integration for text generation and chat
 * - Cloud AI services integration (AWS Bedrock, Azure OpenAI, Google AI)
 * - Open-source LLM integration (Ollama, Hugging Face, Local models)
 * - MCP (Model Context Protocol) server integration
 * - AI-powered IoT device management and analytics
 * - Natural language processing for IoT data
 * - Intelligent automation and decision making
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class AIIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(AIIntegrationApplication.class, args);
    }
}
