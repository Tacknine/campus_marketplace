FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
COPY src/main/resources/shared-config /app/shared-config
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=native", "app.jar"]