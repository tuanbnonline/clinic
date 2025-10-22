# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY report-service/build.gradle.kts ./report-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :report-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY report-service ./report-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :report-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/report-service/build/libs/*.jar report-service.jar
ENTRYPOINT ["java", "-jar", "/report-service.jar"]
