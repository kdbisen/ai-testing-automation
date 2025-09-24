# 🤖 AI Integration Service - Comprehensive Guide

This document provides a comprehensive guide to the AI Integration Service, which brings advanced AI capabilities to the IoT microservices platform.

## 🎯 Overview

The AI Integration Service provides a unified interface for integrating multiple AI providers and services into the IoT platform, enabling:

- **Multi-Provider AI Support**: OpenAI, Azure OpenAI, AWS Bedrock, Google AI, Anthropic, Ollama, Hugging Face, MCP servers
- **IoT-Specific AI Features**: Device troubleshooting, data analysis, predictive maintenance
- **Cost Management**: Track and control AI usage costs
- **Rate Limiting**: Prevent abuse and manage API quotas
- **Caching**: Optimize performance and reduce costs
- **Monitoring**: Comprehensive metrics and observability

## 🏗️ Architecture

### Service Components

```
AI Integration Service
├── AI Orchestration Service    # Main orchestration logic
├── OpenAI Service             # OpenAI GPT integration
├── Ollama Service            # Local LLM integration
├── MCP Service               # Model Context Protocol
├── AI Request Repository     # Data persistence
├── AI Controller            # REST API endpoints
└── Configuration            # Provider configurations
```

### Supported AI Providers

| Provider | Type | Models | Features |
|----------|------|--------|----------|
| **OpenAI** | Cloud | GPT-4, GPT-3.5, DALL-E | Text generation, chat, code generation |
| **Azure OpenAI** | Cloud | GPT-4, GPT-3.5 | Enterprise OpenAI service |
| **AWS Bedrock** | Cloud | Claude, Llama, Titan | Multiple model support |
| **Google AI** | Cloud | Gemini, PaLM | Multimodal capabilities |
| **Anthropic** | Cloud | Claude | Advanced reasoning |
| **Ollama** | Local | Llama, Mistral, CodeLlama | Open-source models |
| **Hugging Face** | Cloud/Local | Various | Model hub integration |
| **MCP Server** | Local | Custom | Model Context Protocol |
| **Local LLM** | Local | Custom | Self-hosted models |

## 🚀 Features

### 1. Multi-Provider AI Support

#### OpenAI Integration
```java
// Generate text with OpenAI
AIRequest request = new AIRequest("req-123", "user-456", "Analyze IoT sensor data", AIProvider.OPENAI, AIRequestType.DATA_ANALYSIS);
String response = openAIService.generateText(request).block();
```

#### Ollama Integration (Local LLMs)
```java
// Use local Ollama models
AIRequest request = new AIRequest("req-124", "user-456", "Generate device configuration", AIProvider.OLLAMA, AIRequestType.CODE_GENERATION);
String response = ollamaService.generateText(request).block();
```

#### MCP Server Integration
```java
// Use MCP server for context-aware processing
AIRequest request = new AIRequest("req-125", "user-456", "Troubleshoot device", AIProvider.MCP_SERVER, AIRequestType.DEVICE_TROUBLESHOOTING);
String response = mcpService.processRequest(request).block();
```

### 2. IoT-Specific AI Features

#### Device Troubleshooting
```bash
curl -X POST http://localhost:8080/api/ai/troubleshoot-device \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-126",
    "userId": "user-456",
    "prompt": "Device temperature sensor showing erratic readings",
    "context": "Device ID: TEMP-001, Location: Warehouse A, Last maintenance: 2024-01-15",
    "aiProvider": "OPENAI",
    "requestType": "DEVICE_TROUBLESHOOTING"
  }'
```

#### Data Analysis
```bash
curl -X POST http://localhost:8080/api/ai/analyze-data \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-127",
    "userId": "user-456",
    "prompt": "Analyze temperature trends for the last 30 days",
    "context": "Temperature data from 50 sensors, average: 22.5°C, range: 18-28°C",
    "aiProvider": "OPENAI",
    "requestType": "DATA_ANALYSIS"
  }'
```

#### Code Generation
```bash
curl -X POST http://localhost:8080/api/ai/generate-code \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-128",
    "userId": "user-456",
    "prompt": "Create a Spring Boot service for IoT device management",
    "context": "Microservices architecture, PostgreSQL database, Redis caching",
    "aiProvider": "OPENAI",
    "requestType": "CODE_GENERATION"
  }'
```

### 3. Chat Interface
```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-129",
    "userId": "user-456",
    "prompt": "How do I configure a new IoT device?",
    "sessionId": "session-123",
    "conversationId": "conv-456",
    "aiProvider": "OPENAI",
    "requestType": "CHAT"
  }'
```

## 🔧 Configuration

### Environment Variables

```bash
# OpenAI Configuration
export OPENAI_API_KEY="sk-your-openai-api-key"

# Azure OpenAI Configuration
export AZURE_OPENAI_API_KEY="your-azure-api-key"
export AZURE_OPENAI_BASE_URL="https://your-resource.openai.azure.com"

# AWS Bedrock Configuration
export AWS_REGION="us-east-1"
export AWS_ACCESS_KEY="your-aws-access-key"
export AWS_SECRET_KEY="your-aws-secret-key"

# Google AI Configuration
export GOOGLE_AI_API_KEY="your-google-ai-api-key"

# Anthropic Configuration
export ANTHROPIC_API_KEY="your-anthropic-api-key"

# Ollama Configuration
export OLLAMA_BASE_URL="http://localhost:11434"

# MCP Server Configuration
export MCP_BASE_URL="http://localhost:3000"

# Hugging Face Configuration
export HUGGING_FACE_API_KEY="your-hugging-face-api-key"
```

### Application Configuration

```yaml
ai:
  providers:
    openai:
      api-key: ${OPENAI_API_KEY:}
      base-url: https://api.openai.com/v1
      default-model: gpt-4o
      timeout: 30s
    ollama:
      base-url: ${OLLAMA_BASE_URL:http://localhost:11434}
      default-model: llama3.1
      timeout: 300s
    mcp-server:
      base-url: ${MCP_BASE_URL:http://localhost:3000}
      timeout: 30s
  
  request:
    default-max-tokens: 1000
    default-temperature: 0.7
    default-top-p: 1.0
    max-retries: 3
    timeout: 60s
    cache-enabled: true
    cache-ttl: 3600s
  
  rate-limit:
    enabled: true
    requests-per-minute: 60
    requests-per-hour: 1000
    requests-per-day: 10000
  
  cost:
    max-cost-per-request: 1.0
    max-cost-per-user-per-day: 10.0
    cost-alert-threshold: 5.0
```

## 📊 API Endpoints

### Core AI Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/ai/generate` | POST | Generate text using AI |
| `/api/ai/chat` | POST | Chat with AI |
| `/api/ai/analyze-data` | POST | Analyze IoT data |
| `/api/ai/troubleshoot-device` | POST | Troubleshoot IoT devices |
| `/api/ai/generate-code` | POST | Generate code |
| `/api/ai/health` | GET | Health check |

### Ollama Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/ai/ollama/models` | GET | List available models |
| `/api/ai/ollama/pull/{modelName}` | POST | Pull a model |

### MCP Server Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/ai/mcp/status` | GET | Get MCP server status |
| `/api/ai/mcp/tools` | GET | List available tools |
| `/api/ai/mcp/context/device/{deviceId}` | GET | Get device context |
| `/api/ai/mcp/tools/{toolName}/execute` | POST | Execute MCP tool |

## 🔄 Request Types

### AI Request Types

| Type | Description | IoT Context Required |
|------|-------------|---------------------|
| `TEXT_GENERATION` | Generate text based on prompt | No |
| `CHAT` | Interactive chat conversation | No |
| `CODE_GENERATION` | Generate code based on requirements | No |
| `DATA_ANALYSIS` | Analyze IoT data and provide insights | Yes |
| `DEVICE_TROUBLESHOOTING` | Help troubleshoot IoT device issues | Yes |
| `PREDICTIVE_MAINTENANCE` | Predict device maintenance needs | Yes |
| `ANOMALY_DETECTION` | Detect anomalies in device behavior | Yes |
| `NATURAL_LANGUAGE_QUERY` | Query IoT data using natural language | Yes |
| `REPORT_GENERATION` | Generate reports from IoT data | Yes |
| `ALERT_ANALYSIS` | Analyze and categorize alerts | Yes |
| `CONFIGURATION_ASSISTANCE` | Help configure IoT devices | Yes |
| `DOCUMENTATION_GENERATION` | Generate documentation | No |
| `TRANSLATION` | Translate text between languages | No |
| `SUMMARIZATION` | Summarize long text or data | No |
| `QUESTION_ANSWERING` | Answer questions about IoT platform | No |

## 💰 Cost Management

### Cost Tracking
- Track tokens used per request
- Calculate costs based on provider pricing
- Monitor daily/monthly usage per user
- Set cost limits and alerts

### Cost Optimization
- Response caching to reduce duplicate requests
- Model selection based on cost/performance trade-offs
- Batch processing for multiple requests
- Local model usage for cost-sensitive operations

## 🚦 Rate Limiting

### Rate Limits
- **Per Minute**: 60 requests
- **Per Hour**: 1,000 requests
- **Per Day**: 10,000 requests
- **Per User**: Configurable limits

### Rate Limiting Strategies
- Token bucket algorithm
- Sliding window counter
- User-based quotas
- Provider-specific limits

## 📈 Monitoring and Observability

### Metrics
- Request count and success rate
- Response latency and throughput
- Token usage and costs
- Provider performance comparison
- Error rates and types

### Logging
- Request/response logging
- Performance metrics
- Error tracking
- Cost analysis

### Health Checks
- Provider availability
- Service health status
- Database connectivity
- Cache status

## 🔒 Security

### API Security
- JWT authentication
- Rate limiting
- Input validation
- Output sanitization

### Data Privacy
- No persistent storage of sensitive data
- Encrypted API communications
- User data isolation
- Audit logging

## 🚀 Deployment

### Docker Deployment
```bash
# Build the service
docker build -t ai-integration-service:latest ./ai-integration-service

# Run with environment variables
docker run -d \
  --name ai-integration-service \
  -p 8080:8080 \
  -e OPENAI_API_KEY="your-api-key" \
  -e OLLAMA_BASE_URL="http://ollama:11434" \
  ai-integration-service:latest
```

### Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: ai-integration-service
spec:
  replicas: 2
  selector:
    matchLabels:
      app: ai-integration-service
  template:
    metadata:
      labels:
        app: ai-integration-service
    spec:
      containers:
      - name: ai-integration-service
        image: ai-integration-service:latest
        ports:
        - containerPort: 8080
        env:
        - name: OPENAI_API_KEY
          valueFrom:
            secretKeyRef:
              name: ai-secrets
              key: openai-api-key
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
```

## 🧪 Testing

### Unit Tests
```java
@Test
void testOpenAITextGeneration() {
    AIRequest request = new AIRequest("test-123", "user-456", "Hello world", AIProvider.OPENAI, AIRequestType.TEXT_GENERATION);
    String response = openAIService.generateText(request).block();
    assertNotNull(response);
}
```

### Integration Tests
```java
@Test
void testAIOrchestration() {
    AIRequest request = aiOrchestrationService.createAIRequest("user-456", "Test prompt", AIProvider.OPENAI, AIRequestType.TEXT_GENERATION);
    String response = aiOrchestrationService.processAIRequest(request).block();
    assertNotNull(response);
}
```

## 📚 Best Practices

### 1. Provider Selection
- Use OpenAI for high-quality text generation
- Use Ollama for cost-sensitive operations
- Use MCP servers for context-aware processing
- Use local models for sensitive data

### 2. Request Optimization
- Set appropriate temperature and top-p values
- Use context to improve response quality
- Implement caching for repeated requests
- Batch similar requests when possible

### 3. Error Handling
- Implement retry logic with exponential backoff
- Handle provider-specific errors gracefully
- Provide fallback providers
- Log errors for debugging

### 4. Cost Management
- Monitor usage patterns
- Set cost limits per user
- Use cheaper models for simple tasks
- Implement request deduplication

## 🔮 Future Enhancements

### Planned Features
- **Multimodal AI**: Image and video processing
- **Fine-tuning**: Custom model training
- **Agent Framework**: Autonomous AI agents
- **Workflow Integration**: AI-powered business processes
- **Real-time Streaming**: Live AI responses
- **Model Comparison**: A/B testing for AI models

### Integration Opportunities
- **IoT Device Management**: AI-powered device configuration
- **Predictive Analytics**: Advanced forecasting
- **Anomaly Detection**: Real-time issue identification
- **Natural Language Interface**: Voice commands for IoT
- **Automated Documentation**: AI-generated documentation
- **Smart Alerts**: Intelligent alert prioritization

## 📖 Examples

### Complete IoT AI Workflow
```java
// 1. Analyze device data
AIRequest analysisRequest = aiOrchestrationService.createAIRequest(
    "user-456", 
    "Analyze temperature sensor data showing high variance", 
    AIProvider.OPENAI, 
    AIRequestType.DATA_ANALYSIS
);
analysisRequest.setContext("Device: TEMP-001, Location: Warehouse A, Data: 30 days");
String analysis = aiOrchestrationService.processAIRequest(analysisRequest).block();

// 2. Troubleshoot based on analysis
AIRequest troubleshootingRequest = aiOrchestrationService.createAIRequest(
    "user-456", 
    "Troubleshoot temperature sensor based on analysis: " + analysis, 
    AIProvider.OPENAI, 
    AIRequestType.DEVICE_TROUBLESHOOTING
);
String troubleshooting = aiOrchestrationService.processAIRequest(troubleshootingRequest).block();

// 3. Generate configuration code
AIRequest codeRequest = aiOrchestrationService.createAIRequest(
    "user-456", 
    "Generate device configuration based on troubleshooting: " + troubleshooting, 
    AIProvider.OPENAI, 
    AIRequestType.CODE_GENERATION
);
String configuration = aiOrchestrationService.processAIRequest(codeRequest).block();
```

This AI Integration Service provides a comprehensive foundation for integrating AI capabilities into your IoT microservices platform, enabling intelligent automation, analysis, and decision-making across all aspects of IoT device management and data processing.
