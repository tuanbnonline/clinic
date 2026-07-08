import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.4.4"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "1.9.25"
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
    implementation(project(":api-internal"))   // P2: port noi bo his-core
    implementation(project(":libraries:audit-util"))
    implementation(project(":libraries:utils"))
    implementation(project(":libraries:core"))
    implementation(project(":libraries:security"))
    implementation(project(":libraries:saga"))
    implementation(project(":libraries:mq-kafka"))
    implementation(project(":libraries:cache-redis"))
    implementation(project(":libraries:excel-util"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-web")
//    implementation("org.springframework.boot:spring-boot-starter-web"){
//        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
//    }
    implementation("org.mybatis.spring.boot:mybatis-spring-boot-starter:3.0.5")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.modelmapper:modelmapper:3.2.2")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
    implementation("io.hypersistence:hypersistence-utils-hibernate-63:3.11.0")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("commons-io:commons-io:2.20.0")

    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    implementation("com.github.gavlyukovskiy:datasource-proxy-spring-boot-starter:1.12.0")
    implementation("org.jxls:jxls-poi:3.0.0")
    implementation("com.alibaba:easyexcel:4.0.3")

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