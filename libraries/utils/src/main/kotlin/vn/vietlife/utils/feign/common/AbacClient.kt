package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.core.payload.request.AbacDecisionRequest
import vn.vietlife.core.payload.request.SyncPolicyRequest
import vn.vietlife.core.payload.response.AbacDecisionResponse

// P1: abac-service hợp nhất vào platform-service; contextId giữ bean tách biệt
@FeignClient(
    name = "platform-service",
    contextId = "abacClient",
    path = "/internal/abac"
)
interface AbacClient {

    @PostMapping("/policies")
    fun syncPolicies(@RequestBody request: SyncPolicyRequest)

    @PostMapping("/policies/batch")
    fun syncPoliciesBatch(@RequestBody requests: List<SyncPolicyRequest>)

    @DeleteMapping("/policies")
    fun invalidatePolicies(
        @RequestParam resource: String,
        @RequestParam action: String
    )

    @PostMapping("/decision")
    fun check(@RequestBody request: AbacDecisionRequest): AbacDecisionResponse
}