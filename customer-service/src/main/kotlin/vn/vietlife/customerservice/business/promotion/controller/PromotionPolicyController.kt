package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionPolicyRequestDTO
import vn.vietlife.customerservice.business.promotion.service.PromotionPolicyService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/promotion-policies")
class PromotionPolicyController(
    private val promotionPolicyService: PromotionPolicyService
) {
    @PostMapping
    fun create(@RequestBody request: PromotionPolicyRequestDTO): BaseResponse {
        return BaseResponse(promotionPolicyService.create(request))
    }

    @PutMapping
    fun update(@RequestBody request: PromotionPolicyRequestDTO): BaseResponse {
        return BaseResponse(promotionPolicyService.update(request))
    }

    @GetMapping
    fun getByProgramId(@RequestParam programId: UUID): BaseResponse {
        return BaseResponse(promotionPolicyService.getByProgramId(programId))
    }
}