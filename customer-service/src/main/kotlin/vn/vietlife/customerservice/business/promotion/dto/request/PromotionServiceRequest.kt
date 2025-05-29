package vn.vietlife.customerservice.business.promotion.dto.request

import vn.vietlife.customerservice.business.promotion.entity.PromotionService

data class PromotionServiceRequest(
    var programId: Long,
    var listServices: List<PromotionService> = emptyList()
)

