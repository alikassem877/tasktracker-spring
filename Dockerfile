# syntax=docker/dockerfile:1

# Stage 1: Build
FROM maven:3.10.2-eclipse-temurin-25-noble AS build

WORKDIR /app

COPY . .

RUN --mount=type=cache,target=/root/.m2 mvn -B -Dmaven.test.skip=true clean package


# Stage 2: Runtime
FROM eclipse-temurin:25.0.5.1_2-jre-noble AS runtime

WORKDIR /app

RUN groupadd --system spring \
    && useradd --system --gid spring --create-home spring

COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

USER spring:spring

EXPOSE 8080

ENV SERVER_PORT=8080

ENTRYPOINT ["java", "-jar", "app.jar"]
