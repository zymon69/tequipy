# Multi-stage build for optimal image size
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Copy gradle files
COPY gradle/ gradle/
COPY gradlew build.gradle.kts settings.gradle.kts ./

# Make gradlew executable and fix line endings
RUN chmod +x gradlew && \
    sed -i 's/\r$//' gradlew

# Download dependencies (cached if gradle files don't change)
RUN ./gradlew dependencies --no-daemon --info || echo "Dependencies download failed"

# Copy source code
COPY src/ src/

# Build the application with verbose output
RUN ./gradlew build -x test --no-daemon --info --stacktrace

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

# Add a non-root user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

WORKDIR /app

# Copy the built application (only the executable JAR, exclude the plain JAR)
COPY --from=builder /app/build/libs/temperature-proxy-api-0.0.1-SNAPSHOT.jar ./

# Change ownership to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "temperature-proxy-api-0.0.1-SNAPSHOT.jar"]