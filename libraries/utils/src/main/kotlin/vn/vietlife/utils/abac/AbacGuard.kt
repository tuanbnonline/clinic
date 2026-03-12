package vn.vietlife.utils.abac

import org.springframework.stereotype.Component
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import vn.vietlife.core.payload.request.AbacDecisionRequest
import vn.vietlife.utils.exception.ForbiddenException
import vn.vietlife.utils.feign.common.AbacClient
import java.util.*
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1

@Component
class AbacGuard(
    private val abacClient: AbacClient,
    private val subjectExtractor: SubjectExtractor,
    private val environmentExtractor: EnvironmentExtractor,
    private val entityResolver: AbacEntityResourceResolver,
    private val jpaEntityLoader: JpaEntityLoader
) {

    fun check(
        resourceClass: KClass<*>,
        action: Action,
        idPath: String,
        args: Array<Any?>
    ) {

        val resourceMap =
            if (idPath.isNotBlank()) {
                val id = resolveIdByPath(idPath, args)
                val entity = jpaEntityLoader.load(resourceClass, id)
                entityResolver.resolve(entity)
            } else {
                mapOf("type" to getResourceCode(resourceClass))
            }

        val permitted = abacClient.check(
            AbacDecisionRequest(
                subject = subjectExtractor.extract(),
                resource = resourceMap,
                action = action,
                environment = environmentExtractor.extract()
            )
        )

        if (permitted.decision !== ResourcePolicyEffect.PERMIT) {
            throw ForbiddenException("forbidden", "Không có quyền thực hiện thao tác")
        }
    }

    fun check(
        resourceMap: Map<String, Any?>,
        action: Action,
    ) {

        val permitted = abacClient.check(
            AbacDecisionRequest(
                subject = subjectExtractor.extract(),
                resource = resourceMap,
                action = action,
                environment = environmentExtractor.extract()
            )
        )

        if (permitted.decision !== ResourcePolicyEffect.PERMIT) {
            throw ForbiddenException("forbidden", "Không có quyền thực hiện thao tác")
        }
    }

    fun resolveIdByPath(
        idPath: String,
        args: Array<Any?>
    ): UUID {

        val parts = idPath.split(".")
        require(parts.isNotEmpty())

        var current: Any? =
            if (parts.size == 1) {
                args.firstOrNull { it is UUID }
            } else {
                args.firstOrNull {
                    it != null &&
                            it::class.simpleName?.equals(parts[0], ignoreCase = true) == true
                }
            }

        val startIndex = if (parts.size == 1) 0 else 1

        for (i in startIndex until parts.size) {
            current ?: break

            val prop = current::class.members
                .filterIsInstance<KProperty1<Any, *>>()
                .firstOrNull { it.name == parts[i] }
                ?: error("Invalid idPath: $idPath")

            current = prop.get(current)
        }

        require(current is UUID) {
            "Resolved id is not UUID: $current"
        }

        return current
    }

    fun getResourceCode(resourceClass: KClass<*>): String {
        val resourceDef = resourceClass.java
            .getAnnotation(ResourceDef::class.java)
            ?: throw IllegalStateException(
                "Missing @ResourceDef on ${resourceClass.simpleName}"
            )

        return resourceDef.code
    }

    private fun isInstanceAction(action: Action): Boolean = action != Action.ADD

}
