FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :customer-service:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/customer-service/build/libs/*.jar customer-service.jar
ENTRYPOINT ["java", "-jar", "/customer-service.jar"]
