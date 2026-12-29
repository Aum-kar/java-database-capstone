# Stage 1: build the Spring Boot jar with Maven and JDK 17
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

# The Maven cache is kept between builds so dependencies are downloaded once
RUN --mount=type=cache,target=/root/.m2 mvn clean package -DskipTests

# Stage 2: run the jar on a lightweight JRE 17 image
FROM eclipse-temurin:17.0.15_6-jre

WORKDIR /app

COPY --from=builder /app/target/back-end-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
