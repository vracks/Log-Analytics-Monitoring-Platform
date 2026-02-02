# Build stage
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Copy parent pom and common module first for better caching
COPY pom.xml ./
COPY common/pom.xml ./common/
COPY common/src ./common/src/

# Copy metrics-service
COPY metrics-service/pom.xml ./metrics-service/
COPY metrics-service/src ./metrics-service/src/

# Build common module first, then metrics-service
RUN mvn -B -f common/pom.xml install -DskipTests
RUN mvn -B -f metrics-service/pom.xml package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -g 1001 -S lamp && \
    adduser -u 1001 -S lamp -G lamp

# Copy the jar file
COPY --from=build /app/metrics-service/target/*.jar app.jar

# Change ownership
RUN chown -R lamp:lamp /app

USER lamp

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8083/actuator/health || exit 1

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
