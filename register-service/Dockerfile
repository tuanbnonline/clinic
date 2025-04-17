FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :register-service:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/register-service/build/libs/*.jar register-service.jar
ENTRYPOINT ["java", "-jar", "/register-service.jar"]
