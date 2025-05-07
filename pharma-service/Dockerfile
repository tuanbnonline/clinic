FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :pharma-service:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/pharma-service/build/libs/*.jar pharma-service.jar
ENTRYPOINT ["java", "-jar", "/pharma-service.jar"]
