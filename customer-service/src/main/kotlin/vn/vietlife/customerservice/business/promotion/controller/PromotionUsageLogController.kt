package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.service.PromotionUsageLogService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/promotion_usage_log")
class PromotionUsageLogController(
    private val promotionUsageLogService: PromotionUsageLogService,
) {
    @GetMapping("total")
    fun getTotalAmount(@RequestParam promotionId: UUID) = BaseResponse(promotionUsageLogService.getTotalAmount(promotionId))
}