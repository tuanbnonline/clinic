package vn.vietlife.sercurity.resource

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component
import vn.vietlife.utils.feign.AdminClient

@Component
class ResourceRegistryRunner(
    private val context: ApplicationContext,
    private val adminClient: AdminClient,
    @Value("\${spring.application.name}") private val serviceName: String
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        context.getBeansWithAnnotation(Entity::class.java)
            .values
            .map { it::class.java }
            .forEach { clazz ->

                val resourceDef = clazz.getAnnotation(ResourceDef::class.java)
                    ?: return@forEach

                val table = clazz.getAnnotation(Table::class.java)

                val payload: Map<String, Any> = mutableMapOf(
                    "code" to resourceDef.code,
                    "name" to resourceDef.name,
                    "ownerService" to serviceName,
                ).apply {
                    table?.schema?.takeIf { it.isNotBlank() }?.let { put("schema", it) }
                    table?.name?.takeIf { it.isNotBlank() }?.let { put("table", it) }
                }

                adminClient.saveCommonCategory(
                    "RESOURCE",
                    payload
                )
            }
    }
}
