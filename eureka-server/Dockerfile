# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY eureka-server/build.gradle.kts ./eureka-server/

# Run Gradle dependencies early to leverage cache
RUN gradle :eureka-server:dependencies --no-daemon

# Now copy the rest of the source code
COPY eureka-server ./eureka-server


# Build the bootJar
RUN gradle :eureka-server:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine
COPY --from=builder /home/app/eureka-server/build/libs/*.jar eureka-server.jar
ENTRYPOINT ["java", "-jar", "/eureka-server.jar"]
