@echo off
title CREATE DOCKERFILES FOR ALL SERVICES
echo ========================================
echo   CREATING DOCKERFILES FOR ALL SERVICES
echo ========================================
echo.

:: Config Server
echo [1/8] Creating Dockerfile for Config Server...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8888
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > config-server\Dockerfile
echo Config Server Dockerfile created!
echo.

:: Discovery Server
echo [2/8] Creating Dockerfile for Discovery Server...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8761
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > discovery-server\Dockerfile
echo Discovery Server Dockerfile created!
echo.

:: Auth Service
echo [3/8] Creating Dockerfile for Auth Service...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8081 9095
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > auth-service\Dockerfile
echo Auth Service Dockerfile created!
echo.

:: Product Service
echo [4/8] Creating Dockerfile for Product Service...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8082
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > product-service\Dockerfile
echo Product Service Dockerfile created!
echo.

:: Order Service
echo [5/8] Creating Dockerfile for Order Service...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8083
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > order-service\Dockerfile
echo Order Service Dockerfile created!
echo.

:: Payment Service
echo [6/8] Creating Dockerfile for Payment Service...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8084
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > payment-service\Dockerfile
echo Payment Service Dockerfile created!
echo.

:: Tracking Service
echo [7/8] Creating Dockerfile for Tracking Service...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8085
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > tracking-service\Dockerfile
echo Tracking Service Dockerfile created!
echo.

:: API Gateway
echo [8/8] Creating Dockerfile for API Gateway...
(
echo FROM eclipse-temurin:21-jre
echo WORKDIR /app
echo COPY target/*.jar app.jar
echo EXPOSE 8080
echo ENTRYPOINT ["java", "-jar", "app.jar"]
) > api-gateway\Dockerfile
echo API Gateway Dockerfile created!
echo.

echo ========================================
echo   ALL DOCKERFILES CREATED SUCCESSFULLY!
echo ========================================
echo.
echo Files created:
dir /s /b Dockerfile | findstr /i "Dockerfile"
echo.
pause
