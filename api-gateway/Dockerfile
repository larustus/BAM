FROM gradle:8.10.2-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY user-manager/build.gradle user-manager/build.gradle
COPY building-manager/build.gradle building-manager/build.gradle
COPY access-control/build.gradle access-control/build.gradle
COPY api-gateway/build.gradle api-gateway/build.gradle
COPY api-gateway/src api-gateway/src
RUN gradle :api-gateway:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/api-gateway/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
