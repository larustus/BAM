FROM gradle:8.10.2-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY user-manager/build.gradle user-manager/build.gradle
COPY building-manager/build.gradle building-manager/build.gradle
COPY access-control/build.gradle access-control/build.gradle
COPY api-gateway/build.gradle api-gateway/build.gradle
COPY user-manager/src user-manager/src
RUN gradle :user-manager:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/user-manager/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
