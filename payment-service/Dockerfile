FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy parent POM
COPY pom.xml ./pom.xml

# Copy payment-service POM
COPY payment-service/pom.xml ./payment-service/pom.xml

# Copy payment-service src
COPY payment-service/src ./payment-service/src

# Build
WORKDIR /app/payment-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/payment-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]