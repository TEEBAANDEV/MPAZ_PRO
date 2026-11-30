FROM gradle:8.10-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY curricular-service ./curricular-service
COPY auth-service/build.gradle ./auth-service/build.gradle
COPY evaluaciones-service/build.gradle ./evaluaciones-service/build.gradle
RUN gradle :curricular-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/curricular-service/build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
