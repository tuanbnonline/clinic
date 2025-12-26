package vn.vietlife.utils.abac

import org.springframework.stereotype.Component

@Component
class ResourceExtractor {

    fun <T : Any> extract(
        resource: T,
        attributes: (T) -> Map<String, Any?>
    ): Map<String, Any> {

        val resourceDef = resource::class.java
            .getAnnotation(ResourceDef::class.java)
            ?: throw IllegalStateException(
                "Resource ${resource::class.simpleName} missing @ResourceDef"
            )

        val map = mutableMapOf<String, Any>(
            "type" to resourceDef.code
        )

        attributes(resource)
            .filterValues { it != null }
            .forEach { (k, v) -> map[k] = v!! }

        return map
    }
}
