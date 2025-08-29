# Step 1: Use a base image with JDK
FROM openjdk:17-jdk-slim

# Step 2: Add a volume for temporary files
VOLUME /tmp

# Step 3: Copy the jar into container
COPY target/propertyservice-0.0.1-SNAPSHOT.jar app.jar

# Step 4: Expose port
EXPOSE 8080

# Step 5: Run the jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
