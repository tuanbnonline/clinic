# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY admin-service/build.gradle.kts ./admin-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :admin-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY admin-service ./admin-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :admin-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/admin-service/build/libs/*.jar admin-service.jar
ENTRYPOINT ["java", "-jar", "/admin-service.jar"]
