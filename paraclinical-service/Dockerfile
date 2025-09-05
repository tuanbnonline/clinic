# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY paraclinical-service/build.gradle.kts ./paraclinical-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :paraclinical-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY paraclinical-service ./paraclinical-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :paraclinical-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/paraclinical-service/build/libs/*.jar paraclinical-service.jar
ENTRYPOINT ["java", "-jar", "/paraclinical-service.jar"]
