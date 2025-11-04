# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY log-service/build.gradle.kts ./log-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :log-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY log-service ./log-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :log-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/log-service/build/libs/*.jar log-service.jar
ENTRYPOINT ["java", "-jar", "/log-service.jar"]
