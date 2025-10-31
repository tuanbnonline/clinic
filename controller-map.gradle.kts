import java.io.File
import org.reflections.Reflections
import org.reflections.scanners.Scanners
import java.net.URLClassLoader

import org.reflections.util.ClasspathHelper
import org.reflections.util.ConfigurationBuilder
import org.springframework.web.bind.annotation.*
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper

buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.reflections:reflections:0.10.2")
        classpath("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.0")
        classpath("org.springframework:spring-web:6.1.3") // 🔹 thêm dòng này
    }
}

tasks.register("generateControllerMap") {
    group = "build setup"
    description = "Scan Spring controllers and generate controller-map.json"

    doLast {
val s=System.currentTimeMillis()
        // 👇 Base package (sửa theo app bạn)
        val basePackage = (project.findProperty("controllerBasePackage") ?: "vn.vlg.his") as String

        // ✅ Lấy đúng thư mục chứa .class đã compile
        val outputDirs = listOf(
            file("${project.buildDir}/classes/kotlin/main"),  // Kotlin
            file("${project.buildDir}/classes/java/main")     // Java
        ).filter { it.exists() }

        // ✅ Kết hợp với classpath dependency để đọc được annotation
        val runtimeClasspath = project.configurations.getByName("runtimeClasspath")
        val urls = (outputDirs.map { it.toURI().toURL() } + runtimeClasspath.map { it.toURI().toURL() }).toTypedArray()

        // ✅ Tạo classloader riêng
        val classLoader = URLClassLoader(urls, Thread.currentThread().contextClassLoader)
        Thread.currentThread().contextClassLoader = classLoader

        // ✅ Build config cho Reflections
        val config = ConfigurationBuilder()
            .setUrls(urls.toList())
            .setScanners(Scanners.TypesAnnotated, Scanners.MethodsAnnotated)
            .addClassLoaders(classLoader)

        val reflections = Reflections(config)

        // ✅ Lấy tất cả controller
        val controllers = reflections.getTypesAnnotatedWith(
            org.springframework.web.bind.annotation.RestController::class.java
        )

        val result = controllers.flatMap { clazz ->
            clazz.methods
                .filter {
                    it.isAnnotationPresent(GetMapping::class.java)
                            || it.isAnnotationPresent(PostMapping::class.java)
                            || it.isAnnotationPresent(PutMapping::class.java)
                            || it.isAnnotationPresent(DeleteMapping::class.java)
                            || it.isAnnotationPresent(RequestMapping::class.java)
                }
                .map { method ->
                    mapOf(
                        "controller" to clazz.name,
                        "method" to method.name,
                        "path" to (
                                method.getAnnotation(GetMapping::class.java)?.value?.firstOrNull()
                                    ?: method.getAnnotation(PostMapping::class.java)?.value?.firstOrNull()
                                    ?: method.getAnnotation(PutMapping::class.java)?.value?.firstOrNull()
                                    ?: method.getAnnotation(DeleteMapping::class.java)?.value?.firstOrNull()
                                    ?: method.getAnnotation(RequestMapping::class.java)?.value?.firstOrNull()
                                    ?: ""
                                ),
                        "httpMethod" to when {
                            method.isAnnotationPresent(GetMapping::class.java) -> "GET"
                            method.isAnnotationPresent(PostMapping::class.java) -> "POST"
                            method.isAnnotationPresent(PutMapping::class.java) -> "PUT"
                            method.isAnnotationPresent(DeleteMapping::class.java) -> "DELETE"
                            else -> "REQUEST"
                        }
                    )
                }
        }

        val outputFile = File("${project.projectDir}/src/main/resources/controller-map.json")
        outputFile.parentFile.mkdirs()

        outputFile.writeText(
            jacksonObjectMapper()
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(result)
        )
        val e=System.currentTimeMillis()-s
        println(e.toString())
        println("✅ Generated controller-map.json with ${result.size} entries at ${outputFile.absolutePath}")
    }
}
