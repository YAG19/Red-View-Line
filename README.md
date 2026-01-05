# Product Review Timeline Application

A comprehensive product review timeline application that tracks and maintains chronological reviews of products over time, with unique Reddit integration capabilities.

## Architecture

This application follows a microservices architecture built with Java Spring Boot, featuring:

- **Authentication Service** (Port 8081) - User authentication and Reddit OAuth
- **Reddit Integration Service** (Port 8082) - Reddit API integration and review sync
- **Review Management Service** (Port 8083) - Native review creation and timeline management
- **Product Registry Service** (Port 8084) - Product catalog and search
- **Notification Service** (Port 8085) - Real-time notifications via Kafka and WebSocket
- **Analytics Service** (Port 8086) - Review analytics and insights
- **Moderation Service** (Port 8087) - Content moderation and admin functions

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- Docker and Docker Compose
- Git

## Quick Start

### 1. Clone and Setup Infrastructure

```bash
# Start all infrastructure services
docker-compose up -d

# Wait for services to be ready (about 30-60 seconds)
docker-compose logs -f postgres kafka elasticsearch
```

### 2. Build and Run Services

```bash
# Build all services
mvn clean install

# Run individual services (in separate terminals)
cd auth-service && mvn spring-boot:run
cd reddit-integration-service && mvn spring-boot:run
cd review-management-service && mvn spring-boot:run
cd product-registry-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd analytics-service && mvn spring-boot:run
cd moderation-service && mvn spring-boot:run
```

### 3. Verify Setup

- **Kafka UI**: http://localhost:8080
- **Elasticsearch**: http://localhost:9200
- **PostgreSQL**: localhost:5432 (user: product_review_user, password: product_review_pass)
- **Redis**: localhost:6379
- **LocalStack (AWS)**: http://localhost:4566

## Development

### Running Tests

```bash
# Run all tests
mvn test

# Run tests for specific service
cd auth-service && mvn test

# Run property-based tests specifically
mvn test -Dtest="**/*Properties"
```

### Database Management

Each service has its own database:
- `auth_service_db`
- `reddit_integration_db`
- `review_management_db`
- `product_registry_db`
- `moderation_service_db`

### Configuration

Environment variables for Reddit OAuth:
```bash
export REDDIT_CLIENT_ID=your-reddit-client-id
export REDDIT_CLIENT_SECRET=your-reddit-client-secret
```

## Service Endpoints

- **Auth Service**: http://localhost:8081
- **Reddit Integration**: http://localhost:8082
- **Review Management**: http://localhost:8083
- **Product Registry**: http://localhost:8084
- **Notification Service**: http://localhost:8085
- **Analytics Service**: http://localhost:8086
- **Moderation Service**: http://localhost:8087

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA
- **Messaging**: Apache Kafka, Spring Kafka
- **Databases**: PostgreSQL, Redis, DynamoDB (LocalStack)
- **Search**: Elasticsearch
- **Testing**: JUnit 5, jqwik (Property-Based Testing), Testcontainers
- **Build**: Maven
- **Containerization**: Docker, Docker Compose

## Project Structure

```
product-review-timeline/
├── auth-service/                 # Authentication and OAuth
├── reddit-integration-service/   # Reddit API integration
├── review-management-service/    # Review CRUD and timelines
├── product-registry-service/     # Product catalog and search
├── notification-service/         # Real-time notifications
├── analytics-service/           # Analytics and insights
├── moderation-service/          # Content moderation
├── common/                      # Shared utilities and models
├── docker-compose.yml           # Infrastructure services
└── pom.xml                     # Parent POM
```
