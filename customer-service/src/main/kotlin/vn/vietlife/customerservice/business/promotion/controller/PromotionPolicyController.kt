package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionPolicyRequestDTO
import vn.vietlife.customerservice.business.promotion.service.PromotionPolicyService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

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
    fun getByProgramId(@RequestParam programId: Long): BaseResponse {
        return BaseResponse(promotionPolicyService.getByProgramId(programId))
    }
}