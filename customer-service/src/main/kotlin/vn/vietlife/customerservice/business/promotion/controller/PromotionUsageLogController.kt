package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionUsageLogSearchRequest
import vn.vietlife.customerservice.business.promotion.service.PromotionUsageLogService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/promotion-usage-log")
class PromotionUsageLogController(
    private val promotionUsageLogService: PromotionUsageLogService,
) {
    @GetMapping("total")
    fun getTotalAmount(@RequestParam promotionId: UUID) = BaseResponse(promotionUsageLogService.getTotalAmount(promotionId))

    @GetMapping
    fun searchPromotionUsageLog(search: PromotionUsageLogSearchRequest, pageable: Pageable) =
        BaseResponse(promotionUsageLogService.searchPromotionUsageLog(search, pageable))
}