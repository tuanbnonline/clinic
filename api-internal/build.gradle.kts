// P2 (kế hoạch hợp nhất): hợp đồng nội bộ giữa các module trong his-core.
// Chỉ chứa interface + DTO thuần (DTO tái dùng từ libraries/utils) — KHÔNG entity, KHÔNG JPA.
plugins {
    kotlin("jvm") version "1.9.25"
}

group = "vn.vietlife"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:3.4.4"))
    implementation(project(":libraries:utils"))
    implementation("org.springframework:spring-web")
}

kotlin {
    jvmToolchain(17)
}
