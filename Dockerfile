# Step 1: Use an official JDK runtime as a parent image
FROM eclipse-temurin:17-jdk-alpine

# Step 2: Set the working directory inside the container
WORKDIR /app

# Step 3: Copy the executable JAR file from your target folder
# Note: Ensure you run 'mvn clean package' before pushing to generate this JAR
COPY target/*.jar app.jar

# Step 4: Expose the port Spring Boot runs on
EXPOSE 8080

# Step 5: Run the JAR file
ENTRYPOINT ["java", "-jar", "app.jar"]