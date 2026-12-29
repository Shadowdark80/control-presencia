# Step 1: compile the service and generate an executable jar with its dependencies
FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# Step 2: only the JRE and jar
FROM eclipse-temurin:27-jre-alpine
WORKDIR /app
COPY --from=build /app/target/authentication-service.jar authentication-service.jar
ENV PORT=8080
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --retries=5 CMD wget -qO- http://localhost:8080/health || exit 1
ENTRYPOINT ["java", "-jar", "authentication-service.jar"]
