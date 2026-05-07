@echo off
REM Run Fraud Detection Application

echo ==========================================
echo Fraud Detection System - Spring Boot App
echo ==========================================
echo.

REM Check if JAR exists
if not exist "target\fraud-detection-1.0.0.jar" (
    echo Building project...
    call mvn clean package -DskipTests
)

echo.
echo Starting application...
echo Access the application at: http://localhost:8080
echo H2 Console: http://localhost:8080/h2-console
echo.

java -jar target\fraud-detection-1.0.0.jar

pause
