# syntax=docker/dockerfile:1

FROM maven:3.10.2-eclipse-temurin-27 AS build

WORKDIR /build

COPY pom.xml .

RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests dependency:go-offline

COPY src ./src

RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests -Dmaven.compiler.proc=full package

FROM eclipse-temurin:27-jre-alpine

RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

COPY --from=build --chown=spring:spring /build/target/*.jar app.jar

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
