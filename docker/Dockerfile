# Multi-stage Dockerfile for Spring Boot application
# Stage 1 builds the WAR file; Stage 2 creates the runtime image.

# --- Build Stage ---
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /build

# Copy Gradle wrapper and dependency files first for layer caching
COPY gradlew gradlew.bat ./
COPY gradle/ gradle/
COPY build.gradle settings.gradle gradle.properties spotless.gradle ./
COPY config/ config/
COPY lib/ lib/

# Download dependencies (cached unless build files change)
RUN ./gradlew dependencies --no-daemon -q

# Copy source code and build the WAR file
COPY src/ src/
RUN ./gradlew bootWar --no-daemon -x test

# --- Runtime Stage ---
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Create upload directory for persistent storage with secure permissions
RUN mkdir -p /app/uploads && chmod 755 /app/uploads

# Copy the WAR file from the build stage
COPY --from=builder /build/build/libs/*.war /app/app.war

# Expose the application port
EXPOSE 9999

# Set environment variable for upload directory
ENV FILE_UPLOAD_DIR=/app/uploads

# Run the application
ENTRYPOINT ["java", "-jar", "/app/app.war"]
