import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.reflections.Reflections
import org.springframework.web.bind.annotation.*
import java.io.File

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
        val basePackage = (project.findProperty("controllerBasePackage") ?: "vn.yourpackage") as String
        val reflections = Reflections(basePackage)
        val controllers = reflections.getTypesAnnotatedWith(RestController::class.java)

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

        println("✅ Generated controller-map.json with ${result.size} entries at ${outputFile.absolutePath}")
    }
}
