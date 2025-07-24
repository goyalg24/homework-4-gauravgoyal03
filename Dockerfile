# Use Java 8 base image
FROM eclipse-temurin:8-jdk

# Set working directory
WORKDIR /app

# Copy the JAR file
COPY target/appdev-0.0.1.jar app.jar

# Expose port
EXPOSE 8080

# Start the app
ENTRYPOINT ["java", "-jar", "app.jar"]