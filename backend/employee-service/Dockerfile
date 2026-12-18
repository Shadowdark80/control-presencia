# Etapa 1: compila el servicio y genera un jar ejecutable con sus dependencias
FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# Etapa 2: solo el JRE y el jar
FROM eclipse-temurin:27-jre-alpine
WORKDIR /app
COPY --from=build /app/target/employee-service.jar employee-service.jar
ENV PORT=8080
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --retries=5 CMD wget -qO- http://localhost:8080/health || exit 1
ENTRYPOINT ["java", "-jar", "employee-service.jar"]
