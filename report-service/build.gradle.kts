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
    maven { url = uri("https://jaspersoft.jfrog.io/artifactory/third-party-ce-artifacts/") }
    maven { url = uri("https://jaspersoft.jfrog.io/artifactory/third-party-ce-releases/") }
}
configurations.all {
    exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
}
dependencies {
    implementation(project(":libraries:utils"))
    implementation(project(":libraries:core"))
    implementation(project(":libraries:audit-util"))
    implementation(project(":libraries:excel-util"))
    implementation(project(":libraries:cache-redis"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    runtimeOnly("org.postgresql:postgresql")
    implementation("io.hypersistence:hypersistence-utils-hibernate-63:3.9.9")
    runtimeOnly("org.jetbrains.kotlinx:kotlinx-datetime:0.6.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    implementation("org.modelmapper:modelmapper:3.2.2")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")

    implementation("org.apache.poi:poi-ooxml:5.4.1")
//    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")

    implementation("net.sf.jasperreports:jasperreports:7.0.3")
    implementation("net.sf.jasperreports:jasperreports-fonts:7.0.3")
    implementation("net.sf.jasperreports:jasperreports-pdf:7.0.3")
    implementation("net.sf.jasperreports:jasperreports-jdt:7.0.3")
    implementation("net.sf.jasperreports:jasperreports-barcode4j:7.0.3")

    implementation("com.fasterxml.jackson.datatype:jackson-datatype-hibernate6:2.19.2")
    implementation("org.springframework.boot:spring-boot-starter-jooq:3.5.4")

    jooqCodegen("org.jooq:jooq-codegen")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    jooqCodegen("org.postgresql:postgresql:42.7.7")

    configurations.all {
        exclude(group = "com.lowagie", module = "itext")
    }
    implementation("org.jxls:jxls-poi:3.0.0")
    implementation("com.google.zxing:core:3.5.4") //generate qr and barcode
    implementation("com.google.zxing:javase:3.5.4")
    implementation("com.alibaba:easyexcel:4.0.3")

}

jooq {
    configuration {
        logging = org.jooq.meta.jaxb.Logging.WARN

        jdbc {
            driver = "org.postgresql.Driver"
            url = "jdbc:postgresql://172.16.0.89:5678/vld_smart_his"
            user = "postgres"
            password = "vld_psql_admin"
        }

        generator {
            name = "org.jooq.codegen.KotlinGenerator"
            database {
                schemata = listOf(
                    org.jooq.meta.jaxb.SchemaMappingType().withInputSchema("system"),
                    org.jooq.meta.jaxb.SchemaMappingType().withInputSchema("hms")
                )
            }
            generate {
                isRecords = false
                isPojos = true
                isDaos = true
            }
            target {
                packageName = "vn.vietlife.reportservice.jooq"
                directory = layout.buildDirectory.dir("generated-sources/jooq").get().asFile.absolutePath
            }
        }
    }
}

// build.gradle.kts
jooq {
    version = "3.19.0" // Match your plugin version

    // Define a code generation execution
    executions {
        create("main") {
            configuration {
                logging = org.jooq.meta.jaxb.Logging.WARN

                jdbc {
                    driver = "org.postgresql.Driver"
                    url = "jdbc:postgresql://172.16.0.89:5678/vld_smart_his"
                    user = "postgres"
                    password = "vld_psql_admin"
                }

                generator {
                    name = "org.jooq.codegen.KotlinGenerator"
                    database {
                        schemata = listOf(
                            org.jooq.meta.jaxb.SchemaMappingType().withInputSchema("system"),
                            org.jooq.meta.jaxb.SchemaMappingType().withInputSchema("hms")
                        )
                    }
                    generate {
                        isRecords = false
                        isPojos = true
                        isDaos = true
                    }
                    target {
                        packageName = "vn.vietlife.reportservice.jooq"
                        directory = layout.buildDirectory.dir("generated-sources/jooq").get().asFile.absolutePath
                    }
                }
            }
        }
    }
}

sourceSets["main"].java {
    srcDir(layout.buildDirectory.dir("generated-sources/jooq"))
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
