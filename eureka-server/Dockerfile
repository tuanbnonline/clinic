FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :eureka-server:bootJar --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/eureka-server/build/libs/*.jar eureka-server.jar
ENTRYPOINT ["java", "-jar", "/eureka-server.jar"]
