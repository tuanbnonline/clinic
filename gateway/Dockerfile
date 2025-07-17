# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY gateway/build.gradle.kts ./gateway/

# Run Gradle dependencies early to leverage cache
RUN gradle :gateway:dependencies --no-daemon

# Now copy the rest of the source code
COPY gateway ./gateway

# Build the bootJar
RUN gradle :gateway:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/gateway/build/libs/*.jar gateway.jar
ENTRYPOINT ["java", "-jar", "/gateway.jar"]
