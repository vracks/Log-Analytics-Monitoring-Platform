# Build stage
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Copy parent pom
COPY pom.xml ./

# Copy api-gateway
COPY api-gateway/pom.xml ./api-gateway/
COPY api-gateway/src ./api-gateway/src/

# Build
RUN mvn -B -f api-gateway/pom.xml package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -g 1001 -S lamp && \
    adduser -u 1001 -S lamp -G lamp

# Copy the jar file
COPY --from=build /app/api-gateway/target/*.jar app.jar

# Change ownership
RUN chown -R lamp:lamp /app

USER lamp

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
