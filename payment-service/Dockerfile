# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY payment-service/build.gradle.kts ./payment-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :payment-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY payment-service ./payment-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :payment-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/payment-service/build/libs/*.jar payment-service.jar
ENTRYPOINT ["java", "-jar", "/payment-service.jar"]
