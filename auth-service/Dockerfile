FROM gradle:8.10-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY auth-service ./auth-service
COPY curricular-service/build.gradle ./curricular-service/build.gradle
COPY evaluaciones-service/build.gradle ./evaluaciones-service/build.gradle
RUN gradle :auth-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/auth-service/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
