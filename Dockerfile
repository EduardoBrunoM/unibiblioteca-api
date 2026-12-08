# Estagio 1: Build e empacotamento com Eclipse Temurin Java 25 + Maven Wrapper
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw clean package -DskipTests -B

# Estagio 2: Runtime enxuto com Eclipse Temurin Java 25 JRE
FROM eclipse-temurin:25-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S unibiblioteca && adduser -S unibiblioteca -G unibiblioteca
COPY --from=build /workspace/target/*.jar /app/app.jar
USER unibiblioteca

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
