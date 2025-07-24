<<<<<<< HEAD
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
=======
FROM eclipse-temurin:17-jre
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
>>>>>>> 1df960d23cbe56d962a9c9869650ca083d3c59d9
