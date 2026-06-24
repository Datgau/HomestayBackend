# Build stage
FROM maven:3.9.6-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM openjdk:17-jdk-slim
WORKDIR /app

# Create non-root user
RUN groupadd -r mushroom && useradd -r -g mushroom mushroom

# Copy jar file
COPY --from=build /app/target/*.jar app.jar

# Create logs directory
RUN mkdir -p /var/log/mushroom-homestay && \
    chown -R mushroom:mushroom /var/log/mushroom-homestay /app

# Switch to non-root user
USER mushroom

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]