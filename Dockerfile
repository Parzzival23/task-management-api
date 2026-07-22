# 1. Start with a lightweight Java 21 environment
FROM eclipse-temurin:21-jdk-alpine

# 2. Create a folder inside the container to hold our app
WORKDIR /app

# 3. Copy the compiled Java program (the .jar file) from your computer into the container
COPY target/*.jar app.jar

# 4. Expose the port your app uses
EXPOSE 8080

# 5. Tell the container what command to run when it starts
ENTRYPOINT ["java", "-jar", "app.jar"]