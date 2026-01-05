#!/bin/bash

# Run all microservices for Product Review Timeline Application

echo "Starting all microservices..."

# Array of services with their directories and ports
services=(
    "auth-service:8081"
    "reddit-integration-service:8082"
    "review-management-service:8083"
    "product-registry-service:8084"
    "notification-service:8085"
    "analytics-service:8086"
    "moderation-service:8087"
)

# Function to run a service
run_service() {
    local service_dir=$1
    local port=$2
    echo "Starting $service_dir on port $port..."
    cd $service_dir
    mvn spring-boot:run &
    cd ..
}

# Start all services
for service in "${services[@]}"; do
    IFS=':' read -r service_dir port <<< "$service"
    run_service $service_dir $port
    sleep 2  # Small delay between starts
done

echo ""
echo "All services started! Check the following URLs:"
echo "- Auth Service: http://localhost:8081"
echo "- Reddit Integration: http://localhost:8082"
echo "- Review Management: http://localhost:8083"
echo "- Product Registry: http://localhost:8084"
echo "- Notification Service: http://localhost:8085"
echo "- Analytics Service: http://localhost:8086"
echo "- Moderation Service: http://localhost:8087"
echo ""
echo "Infrastructure services:"
echo "- Kafka UI: http://localhost:8080"
echo "- Elasticsearch: http://localhost:9200"
echo ""
echo "Press Ctrl+C to stop all services"

# Wait for user input to stop
wait