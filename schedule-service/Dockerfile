# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY schedule-service/build.gradle.kts ./schedule-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :schedule-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY schedule-service ./schedule-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :schedule-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/schedule-service/build/libs/*.jar schedule-service.jar
ENTRYPOINT ["java", "-jar", "/schedule-service.jar"]
