import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.4.4"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "1.9.25"
}

group = "vn.vietlife"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
    maven("https://jaspersoft.jfrog.io/artifactory/third-party-ce-artifacts/")
}

extra["springCloudVersion"] = "2024.0.1"
configurations.all {
    exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
}
dependencies {
    implementation(project(":api-internal"))   // P2: port noi bo his-core
    implementation(project(":libraries:utils"))
    implementation(project(":libraries:word-util"))
    implementation(project(":libraries:core"))
    implementation(project(":libraries:audit-util"))
    implementation(project(":libraries:security"))
    implementation(project(":libraries:cache-redis"))
    implementation(project(":libraries:excel-util"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.modelmapper:modelmapper:3.2.2")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")

    runtimeOnly("org.postgresql:postgresql")
    implementation("org.springframework.cloud:spring-cloud-starter-gateway-mvc")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("pro.verron.office-stamper:engine:2.5.0")
    implementation("org.docx4j:docx4j-core:11.5.3")
    implementation("org.docx4j:docx4j-JAXB-ReferenceImpl:11.5.3")
    implementation("org.jetbrains.kotlin:kotlin-reflect:1.9.0")
    implementation("org.apache.poi:poi:5.2.3")
    implementation("org.apache.poi:poi-ooxml:5.2.3")
    // Core JasperReports (bao gồm PDF exporter)
    implementation("net.sf.jasperreports:jasperreports:7.0.3")
    implementation("net.sf.jasperreports:jasperreports-pdf:7.0.3")

    // Fonts extension
    implementation("net.sf.jasperreports:jasperreports-fonts:7.0.3")

    // Functions
    implementation("net.sf.jasperreports:jasperreports-functions:7.0.3")

    // OpenPDF (nếu muốn xuất PDF với backend OpenPDF)
    implementation("com.github.librepdf:openpdf:1.3.30")

    // Logging
    implementation("commons-logging:commons-logging:1.2")

}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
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

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// P2 (ke hoach hop nhat): module nay duoc dong goi vao his-core, khong con la app doc lap
tasks.named("bootJar") { enabled = false }
tasks.named("jar") { enabled = true }