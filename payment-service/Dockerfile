FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :payment-service:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/payment-service/build/libs/*.jar payment-service.jar
ENTRYPOINT ["java", "-jar", "/payment-service.jar"]
