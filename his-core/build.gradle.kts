import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// P2 (kế hoạch hợp nhất): his-core = outpatient + payment trong một process.
// Hai module cũ giữ nguyên code, chuyển thành library; giao tiếp chéo qua api-internal.
plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.4.4"
    id("io.spring.dependency-management") version "1.1.7"
}
val springCloudVersion by extra("2024.0.1")

group = "vn.vietlife"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}
configurations.all {
    exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
}

dependencies {
    implementation(project(":outpatient-service"))
    implementation(project(":payment-service"))
    // P3 đợt 1
    implementation(project(":pharma-service"))
    implementation(project(":paraclinical-service"))
    implementation(project(":customer-service"))
    // P3 đợt 2
    implementation(project(":admin-service"))
    implementation(project(":api-internal"))

    implementation(project(":libraries:core"))
    implementation(project(":libraries:utils"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:$springCloudVersion")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += "-Xjsr305=strict"
        jvmTarget = "17"
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
