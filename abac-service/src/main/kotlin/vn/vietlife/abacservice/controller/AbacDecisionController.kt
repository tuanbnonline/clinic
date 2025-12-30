package vn.vietlife.abacservice.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.abacservice.service.AbacDecisionService
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import vn.vietlife.core.payload.request.AbacDecisionRequest
import vn.vietlife.core.payload.response.AbacDecisionResponse

@RestController
@RequestMapping("/internal/abac")
class AbacDecisionController(
    private val service: AbacDecisionService
) {

    @PostMapping("/decision")
    fun decide(@RequestBody request: AbacDecisionRequest): AbacDecisionResponse {
        val permit = service.decide(request)
        return AbacDecisionResponse(
            decision = if (permit) ResourcePolicyEffect.PERMIT else ResourcePolicyEffect.DENY
        )
    }
}
