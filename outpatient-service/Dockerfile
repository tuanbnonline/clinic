FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app
COPY . .
RUN gradle :outpatient-service:bootJar  --info --no-daemon

FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/outpatient-service/build/libs/*.jar outpatient-service.jar
ENTRYPOINT ["java", "-jar", "/outpatient-service.jar"]
