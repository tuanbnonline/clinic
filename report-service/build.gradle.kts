import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    kotlin("plugin.jpa") version "1.9.25"
    id("org.springframework.boot") version "3.4.4"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.jooq.jooq-codegen-gradle") version "3.19.25"
}
val springCloudVersion by extra("2024.0.1")

group = "vn.vietlife"
version = "0.0.1-SNAPSHOT"

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:$springCloudVersion")
    }
}
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    runtimeOnly("org.postgresql:postgresql")
    implementation("io.hypersistence:hypersistence-utils-hibernate-63:3.9.9")
    runtimeOnly("org.jetbrains.kotlinx:kotlinx-datetime:0.6.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    implementation("org.modelmapper:modelmapper:3.2.2")

//    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
//    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")

//    implementation(project(":libraries:utils"))
//    implementation(project(":libraries:core"))
    implementation("org.mybatis.spring.boot:mybatis-spring-boot-starter:3.0.5")
    implementation("dev.nicklasw:squiggly-filter-jackson:2.0.1")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-hibernate6:2.19.2")
    implementation("org.springframework.boot:spring-boot-starter-jooq:3.5.4")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    jooqCodegen("org.postgresql:postgresql:42.7.7")
}

jooq {
    version = "3.19.25"
    configuration {
//        basedir = "main/kotlin"
        generator {
            generate {
                records = false
            }
            name = "org.jooq.codegen.KotlinGenerator"
            database {

                schemata = listOf(
                    org.jooq.meta.jaxb.SchemaMappingType().withInputSchema("system"),
                    org.jooq.meta.jaxb.SchemaMappingType().withInputSchema("hms")
                )
            }
            target {
                packageName = "vn.vld.jooq"
                directory = "$projectDir/src/main/kotlin"
            }
        }
        jdbc {
            driver = "org.postgresql.Driver"
            url = "jdbc:postgresql://172.16.0.90:5786/vld_smart_his"
            user = "postgres"
            password = "vld_psql_admin"
        }
    }

}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
        jvmTarget.set(JvmTarget.JVM_17)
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
