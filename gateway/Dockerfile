FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :gateway:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/gateway/build/libs/*.jar gateway.jar
ENTRYPOINT ["java", "-jar", "/gateway.jar"]
