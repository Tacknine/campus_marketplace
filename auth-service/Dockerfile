FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy jar file
COPY target/*.jar app.jar

# Copy application.yml directly to container
COPY src/main/resources/application.yml /app/application.yml

# Expose port
EXPOSE 8081

# Run with external configuration
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.location=/app/application.yml"]