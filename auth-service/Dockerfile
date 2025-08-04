# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY auth-service/build.gradle.kts ./auth-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :auth-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY auth-service ./auth-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :auth-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/auth-service/build/libs/*.jar auth-service.jar
ENTRYPOINT ["java", "-jar", "/auth-service.jar"]
