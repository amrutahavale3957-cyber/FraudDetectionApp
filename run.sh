#!/bin/bash
# Run Fraud Detection Application

cd "$(dirname "$0")"

echo "=========================================="
echo "Fraud Detection System - Spring Boot App"
echo "=========================================="
echo ""

# Check if JAR exists
if [ ! -f "target/fraud-detection-1.0.0.jar" ]; then
    echo "Building project..."
    mvn clean package -DskipTests
fi

echo ""
echo "Starting application..."
echo "Access the application at: http://localhost:8080"
echo "H2 Console: http://localhost:8080/h2-console"
echo ""

java -jar target/fraud-detection-1.0.0.jar
