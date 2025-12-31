package vn.vietlife.abacservice.cache

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import vn.vietlife.core.config.Action
import vn.vietlife.core.payload.AbacResourcePolicy
import java.util.concurrent.ConcurrentHashMap

@Component
class PolicyCache {

    private val cache =
        ConcurrentHashMap<String, List<AbacResourcePolicy>>()

    private val log =
        LoggerFactory.getLogger(PolicyCache::class.java)

    fun put(resource: String, action: Action, policies: List<AbacResourcePolicy>) {
        val key = "$resource:$action"

        cache.compute(key) { _, _ ->
            policies.sortedBy { it.priority }
        }

        log.info("Policy cache updated: key={}, size={}", key, policies.size)
    }

    fun get(resource: String, action: Action): List<AbacResourcePolicy> =
        cache["$resource:$action"]?.toList() ?: emptyList()

    fun remove(resource: String, action: Action) {
        cache.remove("$resource:$action")
        log.info("Policy cache removed: {}:{}", resource, action)
    }

    fun clear() {
        cache.clear()
        log.warn("Policy cache cleared")
    }
}
