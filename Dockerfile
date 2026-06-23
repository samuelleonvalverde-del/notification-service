FROM maven:3.8.1-openjdk-17 AS builder

WORKDIR /build
COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM openjdk:17-slim

WORKDIR /app

COPY --from=builder /build/target/notification-service-*.jar notification-service.jar

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8085/ping || exit 1

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "/app/notification-service.jar"]

