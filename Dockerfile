# Build from source — no local Java or Maven required.
# Used when BUILD_FROM_SOURCE=true in start.sh

# Stage 1: Maven build
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
# Copy pom first to cache dependencies as a separate layer
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Minimal JRE runtime
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
