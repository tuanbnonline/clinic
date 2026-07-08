# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY platform-service/build.gradle.kts ./platform-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :platform-service:dependencies --no-daemon

# Now copy the rest of the source code (platform aggregates 4 modules)
COPY platform-service ./platform-service
COPY auth-service ./auth-service
COPY abac-service ./abac-service
COPY file-service ./file-service
COPY log-service ./log-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :platform-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine

# Install timezone data for Alpine
RUN apk add --no-cache tzdata \
    && cp /usr/share/zoneinfo/Asia/Ho_Chi_Minh /etc/localtime \
    && echo "Asia/Ho_Chi_Minh" > /etc/timezone

# Set environment timezone
ENV TZ=Asia/Ho_Chi_Minh
ENV JAVA_OPTS="-Duser.timezone=Asia/Ho_Chi_Minh"

COPY --from=builder /home/app/platform-service/build/libs/*.jar /platform-service.jar
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /platform-service.jar"]
