FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :admin-service:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/admin-service/build/libs/*.jar admin-service.jar
ENTRYPOINT ["java", "-jar", "/admin-service.jar"]
