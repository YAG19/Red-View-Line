#!/bin/bash

# Build script for Product Review Timeline Application

echo "Building Product Review Timeline Application..."

# Build parent project and all modules
echo "Building all modules..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo ""
    echo "To run the application:"
    echo "1. Start infrastructure: docker-compose up -d"
    echo "2. Run services individually or use the run-all.sh script"
else
    echo "❌ Build failed!"
    exit 1
fi