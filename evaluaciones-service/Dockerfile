FROM gradle:8.10-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY evaluaciones-service ./evaluaciones-service
COPY auth-service/build.gradle ./auth-service/build.gradle
COPY curricular-service/build.gradle ./curricular-service/build.gradle
RUN gradle :evaluaciones-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/evaluaciones-service/build/libs/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
