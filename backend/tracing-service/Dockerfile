FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY ../pom.xml ./parent-pom.xml
COPY ../common/pom.xml ./common/pom.xml
COPY ../common/src ./common/src

RUN mvn -f ./parent-pom.xml -pl common install -DskipTests -q

COPY pom.xml .
COPY src ./src

RUN mvn package -DskipTests -q

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
