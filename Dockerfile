# Stage 1: Build & Dependencies Layer Caching
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Install Maven in Alpine build stage for fast build execution
RUN apk add --no-cache maven

# Copy pom.xml first to leverage Docker layer caching for dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# Copy source code and compile final executable JAR
COPY src src
RUN mvn package -DskipTests

# Stage 2: Production Minimal Runtime Image
FROM eclipse-temurin:21-jre-alpine AS production
WORKDIR /app

# Hardening: Run as non-root user (UID/GID 1001)
RUN addgroup -g 1001 -S appgroup && adduser -S appuser -u 1001 -G appgroup

# Copy compiled JAR with ownership assigned to appuser
COPY --from=build --chown=appuser:appgroup /app/target/resource-booking-api-1.0.0.jar app.jar

# Switch to non-root user
USER appuser

EXPOSE 8080

# Native healthcheck using Spring Boot Actuator endpoint
HEALTHCHECK --interval=30s --timeout=3s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
