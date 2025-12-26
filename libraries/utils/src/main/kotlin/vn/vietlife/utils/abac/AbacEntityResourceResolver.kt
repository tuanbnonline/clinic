package vn.vietlife.utils.abac

import org.springframework.stereotype.Component
import kotlin.reflect.KProperty1
import kotlin.reflect.full.findAnnotation

@Component
class AbacEntityResourceResolver {

    fun resolve(resource: Any): Map<String, Any> {
        val resourceDef = resource::class.java
            .getAnnotation(ResourceDef::class.java)
            ?: error("Missing @ResourceDef on ${resource::class.simpleName}")

        val attributes = resource::class.members
            .filterIsInstance<KProperty1<Any, *>>()
            .mapNotNull { prop ->
                val attr = prop.findAnnotation<AbacAttribute>() ?: return@mapNotNull null
                val name = attr.name.ifBlank { prop.name }
                name to prop.get(resource)
            }
            .filter { it.second != null }
            .toMap()

        return mutableMapOf<String, Any>().apply {
            put("type", resourceDef.code)
            attributes
                .filterValues { it != null }
                .forEach { (k, v) -> put(k, v!!) }
        }
    }
}
