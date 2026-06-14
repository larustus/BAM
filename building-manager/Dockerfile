FROM gradle:8.10.2-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY user-manager/build.gradle user-manager/build.gradle
COPY building-manager/build.gradle building-manager/build.gradle
COPY access-control/build.gradle access-control/build.gradle
COPY api-gateway/build.gradle api-gateway/build.gradle
COPY building-manager/src building-manager/src
RUN gradle :building-manager:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/building-manager/build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
