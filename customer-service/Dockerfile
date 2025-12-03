# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

# Copy only dependency declarations first (to cache 'gradle build' better)
COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY customer-service/build.gradle.kts ./customer-service/

# Run Gradle dependencies early to leverage cache
RUN gradle :customer-service:dependencies --no-daemon

# Now copy the rest of the source code
COPY customer-service ./customer-service
COPY libraries ./libraries

# Build the bootJar
RUN gradle :customer-service:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine

# Install timezone data for Alpine
RUN apk add --no-cache tzdata \
    && cp /usr/share/zoneinfo/Asia/Ho_Chi_Minh /etc/localtime \
    && echo "Asia/Ho_Chi_Minh" > /etc/timezone

# Set environment timezone
ENV TZ=Asia/Ho_Chi_Minh
ENV JAVA_OPTS="-Duser.timezone=Asia/Ho_Chi_Minh"

COPY --from=builder /home/app/customer-service/build/libs/*.jar /customer-service.jar
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /customer-service.jar"]
