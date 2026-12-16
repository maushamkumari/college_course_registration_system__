# Stage 1: Build Spring Boot application JAR using Maven & Java 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy Maven descriptor first for dependency layer caching
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy source code (backend + static frontend) and build JAR
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Lightweight Java 17 JRE runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/course-registration-0.0.1-SNAPSHOT.jar app.jar

# Render/Railway automatically inject PORT; defaults to 8080 via application.properties
EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
