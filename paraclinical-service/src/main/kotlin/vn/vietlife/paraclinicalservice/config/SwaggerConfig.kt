package vn.vietlife.paraclinicalservice.config

import io.swagger.v3.core.converter.AnnotatedType
import io.swagger.v3.core.converter.ModelConverters
import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.responses.ApiResponses
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springdoc.core.customizers.OperationCustomizer
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.core.ResolvableType
import vn.vietlife.utils.payload.BaseResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import java.util.concurrent.ConcurrentHashMap

@Configuration
@OpenAPIDefinition
@Profile("dev", "test")
class SwaggerConfig : ApplicationContextAware {
    private lateinit var applicationContext: ApplicationContext
    private val schemaCache = ConcurrentHashMap<String, Schema<Any>>()

    override fun setApplicationContext(applicationContext: ApplicationContext) {
        this.applicationContext = applicationContext
    }

    @Bean
    fun openAPI(): OpenAPI = OpenAPI().info(
        Info()
            .title("Paraclinical API")
            .version("1.0")
            .description("API Paraclinical Aggregation")
    )
        .addSecurityItem(SecurityRequirement().addList("bearerAuth"))
        .components(
            Components().addSecuritySchemes(
                "bearerAuth",
                SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
            )
        )

    @Bean
    fun baseResponseOperationCustomizer(): OperationCustomizer {
        return OperationCustomizer { operation, handlerMethod ->
            val returnType = ResolvableType.forMethodReturnType(handlerMethod.method)

            if (returnType.rawClass == BaseResponse::class.java) {
                val dataType = returnType.getGeneric(0)

                val schema = Schema<Any>().apply {
                    type = "object"
                    properties = linkedMapOf(
                        "status" to createSchema("integer", "int32", "Response status").apply { example = 200 },
                        "code" to createSchema("integer", "int32", "Response code").apply { example = 0 },
                        "message" to createSchema("string", description = "Response message").apply { example = "OK" },
                        "data" to schemaForType(dataType)
                    )
                }

                val apiResponse = ApiResponse().apply {
                    description = "Success"
                    content = Content().addMediaType("application/json", MediaType().schema(schema))
                }

                operation.responses = ApiResponses().addApiResponse("200", apiResponse)
            }

            operation
        }
    }

    @Bean
    fun openApiCustomizer(): OpenApiCustomizer {
        return OpenApiCustomizer { openApi ->
            // Initialize components if needed
            if (openApi.components == null) {
                openApi.components = Components()
            }
            if (openApi.components.schemas == null) {
                openApi.components.schemas = mutableMapOf()
            }
        }
    }

    fun schemaForType(resolvableType: ResolvableType): Schema<Any> {
        val resolvedType = resolvableType.resolve() ?: Object::class.java
        val cacheKey = "${resolvedType.name}_${resolvableType.hashCode()}"

        // Check cache first
        schemaCache[cacheKey]?.let { return it }

        val schema = when {
            // Handle Spring Data Page<T>
            resolvedType == org.springframework.data.domain.Page::class.java ->
                createPageSchema(resolvableType.getGeneric(0))

            // Handle Slice<T>
            resolvedType == org.springframework.data.domain.Slice::class.java ->
                createSliceSchema(resolvableType.getGeneric(0))

            // Handle other types
            else -> createSchemaForType(resolvableType)
        }

        // Cache the result
        schemaCache[cacheKey] = schema
        return schema
    }

    private fun createPageSchema(itemType: ResolvableType): Schema<Any> {
        val itemSchema = createSchemaForType(itemType)

        return Schema<Any>().apply {
            type = "object"
            properties = linkedMapOf(
                "content" to Schema<Any>().apply {
                    type = "array"
                    items = itemSchema
                },
                "page" to Schema<Any>().apply {
                    type = "object"
                    properties = linkedMapOf(
                        "size" to createSchema("integer", "int32", "Number of elements in current page"),
                        "number" to createSchema("integer", "int32", "Current page number (0-based)"),
                        "totalElements" to createSchema(
                            "integer",
                            "int64",
                            "Total number of elements across all pages"
                        ),
                        "totalPages" to createSchema("integer", "int32", "Total number of pages")
                    )
                }
            )
        }
    }

    private fun createSliceSchema(itemType: ResolvableType): Schema<Any> {
        val itemSchema = createSchemaForType(itemType)

        return Schema<Any>().apply {
            type = "object"
            properties = linkedMapOf(
                "content" to Schema<Any>().apply {
                    type = "array"
                    items = itemSchema
                },
                "size" to createSchema("integer", "int32", "Number of elements in current slice"),
                "number" to createSchema("integer", "int32", "Current slice number (0-based)"),
                "first" to Schema<Any>().apply { type = "boolean" },
                "last" to Schema<Any>().apply { type = "boolean" },
                "empty" to Schema<Any>().apply { type = "boolean" },
                "numberOfElements" to createSchema("integer", "int32", "Number of elements in current slice")
            )
        }
    }

    private fun createSchemaForType(resolvableType: ResolvableType): Schema<Any> {
        val resolvedType = resolvableType.resolve() ?: Object::class.java

        // Primitive types - use when expression for better readability
        return when (resolvedType) {
            String::class.java -> Schema<Any>().apply { type = "string" }
            Int::class.java, Integer::class.java -> Schema<Any>().apply { type = "integer"; format = "int32" }
            Long::class.java -> Schema<Any>().apply { type = "integer"; format = "int64" }
            Boolean::class.java -> Schema<Any>().apply { type = "boolean" }
            Float::class.java -> Schema<Any>().apply { type = "number"; format = "float" }
            Double::class.java -> Schema<Any>().apply { type = "number"; format = "double" }
            UUID::class.java -> Schema<Any>().apply { type = "string"; format = "uuid" }
            LocalDate::class.java -> Schema<Any>().apply { type = "string"; format = "date" }
            LocalDateTime::class.java -> Schema<Any>().apply { type = "string"; format = "date-time" }

            // Handle collections
            else -> when {
                Collection::class.java.isAssignableFrom(resolvedType) ||
                        Iterable::class.java.isAssignableFrom(resolvedType) -> {
                    val itemType = resolvableType.getGeneric(0)
                    Schema<Any>().apply {
                        type = "array"
                        items = createSchemaForType(itemType)
                    }
                }

                // Handle maps
                Map::class.java.isAssignableFrom(resolvedType) -> {
                    val valueType = resolvableType.getGeneric(1)
                    Schema<Any>().apply {
                        type = "object"
                        additionalProperties = createSchemaForType(valueType)
                    }
                }

                // Handle Optional
                java.util.Optional::class.java == resolvedType -> {
                    val itemType = resolvableType.getGeneric(0)
                    val itemSchema = createSchemaForType(itemType)
                    Schema<Any>().apply {
                        oneOf = listOf(itemSchema, Schema<Any>().apply {
                            type = "object";
                            description = "null value"
                        })
                        description = "Optional value"
                    }
                }

                // Handle complex types
                !resolvedType.isPrimitive && resolvedType != Object::class.java ->
                    createComplexTypeSchema(resolvedType)

                // Fallback
                else -> Schema<Any>().apply {
                    type = "object"
                    description = "Schema for ${resolvedType.simpleName}"
                }
            }
        }
    }

    private fun createComplexTypeSchema(clazz: Class<*>): Schema<Any> {
        return try {
            val annotatedType = AnnotatedType(clazz)
            val resolvedSchema = ModelConverters.getInstance().resolveAsResolvedSchema(annotatedType)

            resolvedSchema.schema ?: createInterfaceFallbackSchema(clazz)
        } catch (e: Exception) {
            println("Could not generate schema for ${clazz.simpleName}: ${e.message}")
            createInterfaceFallbackSchema(clazz)
        }
    }

    private fun createInterfaceFallbackSchema(clazz: Class<*>): Schema<Any> {
        return Schema<Any>().apply {
            type = "object"
            description = "Schema for ${clazz.simpleName}"

            if (clazz.isInterface) {
                val properties = linkedMapOf<String, Schema<Any>>()

                clazz.declaredMethods
                    .filter { method ->
                        method.name.startsWith("get") &&
                                method.parameterCount == 0 &&
                                method.returnType != Void.TYPE &&
                                method.returnType != Void::class.java
                    }
                    .forEach { method ->
                        val propertyName = method.name.substring(3).replaceFirstChar { it.lowercase() }
                        val propertySchema = when (method.returnType) {
                            String::class.java -> Schema<Any>().apply { type = "string" }
                            Int::class.java, Integer::class.java -> Schema<Any>().apply {
                                type = "integer"; format = "int32"
                            }

                            Long::class.java -> Schema<Any>().apply { type = "integer"; format = "int64" }
                            Boolean::class.java -> Schema<Any>().apply { type = "boolean" }
                            UUID::class.java -> Schema<Any>().apply { type = "string"; format = "uuid" }
                            LocalDate::class.java -> Schema<Any>().apply { type = "string"; format = "date" }
                            LocalDateTime::class.java -> Schema<Any>().apply { type = "string"; format = "date-time" }
                            else -> Schema<Any>().apply { type = "string"; description = method.returnType.simpleName }
                        }
                        properties[propertyName] = propertySchema
                    }

                this.properties = properties
            }
        }
    }

    private fun createSchema(type: String, format: String? = null, description: String? = null): Schema<Any> {
        return Schema<Any>().apply {
            this.type = type
            format?.let { this.format = it }
            description?.let { this.description = it }
        }
    }
}