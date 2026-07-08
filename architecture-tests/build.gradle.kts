// Module kiểm tra ranh giới kiến trúc (P0 của kế hoạch hợp nhất).
// Chạy: ./gradlew :architecture-tests:test — bắt buộc pass trong CI.
plugins {
    kotlin("jvm") version "1.9.25"
}

group = "vn.vietlife"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // BOM để resolve version các dependency transitive của module service
    testImplementation(platform("org.springframework.boot:spring-boot-dependencies:3.4.4"))
    testImplementation(platform("org.springframework.cloud:spring-cloud-dependencies:2024.0.1"))

    // Các module cần soi ranh giới — mở rộng dần theo tiến độ hợp nhất (P2: thêm his-core modules)
    testImplementation(project(":payment-service"))
    testImplementation(project(":outpatient-service"))

    testImplementation("com.tngtech.archunit:archunit-junit5:1.3.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
}

tasks.test {
    useJUnitPlatform()
}
