#!/bin/bash

# IoT Platform Deployment Script
# This script deploys the entire IoT microservices platform

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check prerequisites
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    if ! command_exists docker; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    if ! command_exists docker-compose; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    
    if ! command_exists java; then
        print_warning "Java is not installed. Some services may not build properly."
    fi
    
    if ! command_exists mvn; then
        print_warning "Maven is not installed. Some services may not build properly."
    fi
    
    print_success "Prerequisites check completed"
}

# Function to build all services
build_services() {
    print_status "Building all microservices..."
    
    services=("service-registry" "config-server" "api-gateway" "device-management-service" "data-processing-service")
    
    for service in "${services[@]}"; do
        print_status "Building $service..."
        cd "$service"
        
        if [ -f "pom.xml" ]; then
            ./mvnw clean package -DskipTests
            print_success "$service built successfully"
        else
            print_warning "No pom.xml found in $service, skipping build"
        fi
        
        cd ..
    done
    
    print_success "All services built successfully"
}

# Function to start infrastructure services
start_infrastructure() {
    print_status "Starting infrastructure services..."
    
    # Start PostgreSQL, Redis, Kafka, Zookeeper
    docker-compose up -d postgres redis zookeeper kafka
    
    # Wait for services to be ready
    print_status "Waiting for infrastructure services to be ready..."
    sleep 30
    
    # Check if services are running
    if docker-compose ps postgres | grep -q "Up"; then
        print_success "PostgreSQL is running"
    else
        print_error "PostgreSQL failed to start"
        exit 1
    fi
    
    if docker-compose ps redis | grep -q "Up"; then
        print_success "Redis is running"
    else
        print_error "Redis failed to start"
        exit 1
    fi
    
    if docker-compose ps kafka | grep -q "Up"; then
        print_success "Kafka is running"
    else
        print_error "Kafka failed to start"
        exit 1
    fi
}

# Function to start microservices
start_microservices() {
    print_status "Starting microservices..."
    
    # Start in order: Service Registry -> Config Server -> API Gateway -> Business Services
    docker-compose up -d service-registry
    sleep 20
    
    docker-compose up -d config-server
    sleep 20
    
    docker-compose up -d api-gateway
    sleep 20
    
    docker-compose up -d device-management-service data-processing-service user-auth-service notification-service
    sleep 30
    
    print_success "All microservices started"
}

# Function to start monitoring services
start_monitoring() {
    print_status "Starting monitoring services..."
    
    docker-compose up -d prometheus grafana
    
    sleep 20
    
    if docker-compose ps prometheus | grep -q "Up"; then
        print_success "Prometheus is running at http://localhost:9090"
    else
        print_error "Prometheus failed to start"
    fi
    
    if docker-compose ps grafana | grep -q "Up"; then
        print_success "Grafana is running at http://localhost:3000 (admin/admin)"
    else
        print_error "Grafana failed to start"
    fi
}

# Function to check service health
check_service_health() {
    print_status "Checking service health..."
    
    services=(
        "service-registry:8761"
        "config-server:8888"
        "api-gateway:8080"
        "device-management-service:8081"
        "data-processing-service:8082"
        "user-auth-service:8083"
        "notification-service:8084"
    )
    
    for service in "${services[@]}"; do
        name=$(echo $service | cut -d: -f1)
        port=$(echo $service | cut -d: -f2)
        
        if curl -f "http://localhost:$port/actuator/health" >/dev/null 2>&1; then
            print_success "$name is healthy"
        else
            print_warning "$name health check failed"
        fi
    done
}

# Function to display service URLs
display_service_urls() {
    print_status "Service URLs:"
    echo ""
    echo "🌐 API Gateway: http://localhost:8080"
    echo "📊 Service Registry: http://localhost:8761"
    echo "⚙️  Config Server: http://localhost:8888"
    echo "📱 Device Management: http://localhost:8081"
    echo "📈 Data Processing: http://localhost:8082"
    echo "🔐 User Auth: http://localhost:8083"
    echo "🔔 Notifications: http://localhost:8084"
    echo "📊 Prometheus: http://localhost:9090"
    echo "📈 Grafana: http://localhost:3000"
    echo ""
    echo "📚 API Documentation:"
    echo "  - Device Management: http://localhost:8081/swagger-ui.html"
    echo "  - Data Processing: http://localhost:8082/swagger-ui.html"
    echo "  - User Auth: http://localhost:8083/swagger-ui.html"
    echo "  - Notifications: http://localhost:8084/swagger-ui.html"
    echo ""
}

# Function to stop all services
stop_all() {
    print_status "Stopping all services..."
    docker-compose down
    print_success "All services stopped"
}

# Function to clean up
cleanup() {
    print_status "Cleaning up..."
    docker-compose down -v
    docker system prune -f
    print_success "Cleanup completed"
}

# Function to show logs
show_logs() {
    if [ -z "$1" ]; then
        print_status "Showing logs for all services..."
        docker-compose logs -f
    else
        print_status "Showing logs for $1..."
        docker-compose logs -f "$1"
    fi
}

# Function to show help
show_help() {
    echo "IoT Platform Deployment Script"
    echo ""
    echo "Usage: $0 [COMMAND]"
    echo ""
    echo "Commands:"
    echo "  start       Start the entire platform"
    echo "  stop        Stop all services"
    echo "  restart     Restart all services"
    echo "  build       Build all microservices"
    echo "  health      Check service health"
    echo "  logs        Show logs for all services"
    echo "  logs [svc]  Show logs for specific service"
    echo "  urls        Display service URLs"
    echo "  cleanup     Stop services and clean up volumes"
    echo "  help        Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 start"
    echo "  $0 logs api-gateway"
    echo "  $0 health"
}

# Main script logic
case "${1:-start}" in
    "start")
        check_prerequisites
        start_infrastructure
        start_microservices
        start_monitoring
        check_service_health
        display_service_urls
        ;;
    "stop")
        stop_all
        ;;
    "restart")
        stop_all
        sleep 5
        check_prerequisites
        start_infrastructure
        start_microservices
        start_monitoring
        check_service_health
        display_service_urls
        ;;
    "build")
        check_prerequisites
        build_services
        ;;
    "health")
        check_service_health
        ;;
    "logs")
        show_logs "$2"
        ;;
    "urls")
        display_service_urls
        ;;
    "cleanup")
        cleanup
        ;;
    "help")
        show_help
        ;;
    *)
        print_error "Unknown command: $1"
        show_help
        exit 1
        ;;
esac
