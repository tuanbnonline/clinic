# --- Build Stage ---
FROM gradle:8.5-jdk17 AS builder
WORKDIR /home/app

COPY settings.gradle.kts .
COPY build.gradle.kts .
COPY his-core/build.gradle.kts ./his-core/

RUN gradle :his-core:dependencies --no-daemon

COPY his-core ./his-core
COPY outpatient-service ./outpatient-service
COPY payment-service ./payment-service
COPY api-internal ./api-internal
COPY libraries ./libraries

RUN gradle :his-core:bootJar --info --no-daemon

# --- Runtime Stage ---
FROM eclipse-temurin:17-jdk-alpine

RUN apk add --no-cache tzdata \
    && cp /usr/share/zoneinfo/Asia/Ho_Chi_Minh /etc/localtime \
    && echo "Asia/Ho_Chi_Minh" > /etc/timezone

ENV TZ=Asia/Ho_Chi_Minh
ENV JAVA_OPTS="-Duser.timezone=Asia/Ho_Chi_Minh"

COPY --from=builder /home/app/his-core/build/libs/*.jar /his-core.jar
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /his-core.jar"]
