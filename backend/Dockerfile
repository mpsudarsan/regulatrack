# ==============================================================================
# RegulaTrack Backend Dockerfile (Multi-stage build)
# Stage 1: Maven + JDK 17 to build executable jar
# Stage 2: Lightweight JRE 17 Alpine runtime
# ==============================================================================

# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build jar
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Lightweight runtime image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create reports storage directory for local regulatory PDF archive fallback
RUN mkdir -p /app/reports

# Copy built artifact from build stage
COPY --from=build /app/target/regulatrack-core-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
