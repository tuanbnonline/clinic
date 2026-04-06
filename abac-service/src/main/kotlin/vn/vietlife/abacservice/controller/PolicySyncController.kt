package vn.vietlife.abacservice.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.abacservice.cache.PolicyCache
import vn.vietlife.core.config.Action
import vn.vietlife.core.payload.request.SyncPolicyRequest

@RestController
@RequestMapping("/internal/abac")
class PolicySyncController(
    private val policyCache: PolicyCache
) {

    @PostMapping("/policies")
    fun sync(@RequestBody request: SyncPolicyRequest) {

        policyCache.put(
            request.resourceCode,
            Action.valueOf(request.actionCode),
            request.policies
        )
    }

    @PostMapping("/policies/batch")
    fun syncBatch(@RequestBody requests: List<SyncPolicyRequest>) {
        policyCache.clear()

        if (requests.isEmpty()) return

        requests.forEach { request ->
            policyCache.put(
                request.resourceCode,
                Action.valueOf(request.actionCode),
                request.policies
            )
        }
    }

    @DeleteMapping("/policies")
    fun invalidate(
        @RequestParam resource: String,
        @RequestParam action: String
    ) {
        policyCache.remove(resource, Action.valueOf(action))
    }
}
