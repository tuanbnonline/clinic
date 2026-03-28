package vn.vietlife.abacservice.service

import org.springframework.stereotype.Service
import vn.vietlife.abacservice.cache.PolicyCache
import vn.vietlife.abacservice.utils.AbacUtils
import vn.vietlife.core.payload.request.AbacDecisionRequest

@Service
class AbacDecisionService(
    private val policyCache: PolicyCache
) {

    fun decide(request: AbacDecisionRequest): Boolean {

        // 1. Lấy resource code
        val resourceCode = request.resource["type"] as? String
            ?: return false // default DENY nếu request sai

        val action = request.action

        // 2. Lấy policy từ cache
        val policies = policyCache.get(resourceCode, action)
        if (policies.isEmpty()) {
            //TODO: Tạm để PERMIT, Check lại vì ưu tiên DENY
//            return false // DEFAULT PERMIT
            return true // DEFAULT PERMIT
        }

        // 3. Build rulesByPolicy từ policy (KHÔNG DB, KHÔNG repo)
        val rulesByPolicy = policies
            .filter { it.id != null }
            .associate { policy ->
                policy.id!! to policy.rules
            }

        // 4. Evaluate bằng AbacUtils
        return AbacUtils.evaluatePolicy(
            policies = policies,
            rulesByPolicy = rulesByPolicy,
            subject = request.subject,
            resource = request.resource,
            environment = request.environment ?: emptyMap()
        )
    }
}
