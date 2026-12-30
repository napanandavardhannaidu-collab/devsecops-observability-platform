
# Stage 1: Build application
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests


# Stage 2: Secure runtime
FROM eclipse-temurin:21-jre

WORKDIR /app

# Update Ubuntu security packages and remove unused Pebble binary
RUN apt-get update \
    && DEBIAN_FRONTEND=noninteractive apt-get upgrade -y \
    && rm -rf /var/lib/apt/lists/* \
    && rm -f /usr/bin/pebble

# Create non-root application user
RUN useradd --system --create-home --shell /usr/sbin/nologin appuser

# Copy application JAR
COPY --from=build /app/target/*.jar app.jar

# Set ownership
RUN chown appuser:appuser app.jar

# Run as non-root user
USER appuser

EXPOSE 8001

# Application health check
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8001/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
