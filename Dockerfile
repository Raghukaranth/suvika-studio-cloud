# syntax=docker/dockerfile:1
# One Dockerfile for every service; SERVICE picks the Maven module.
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -q -B -pl ${SERVICE} -am -DskipTests clean package \
    && cp ${SERVICE}/target/*.jar /app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
