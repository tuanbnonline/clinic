package vn.vietlife.customerservice.business.promotion.dto.request

import vn.vietlife.customerservice.business.promotion.entity.PromotionService
import java.util.*

data class PromotionServiceRequest(
    var programId: UUID,
    var listServices: List<PromotionService> = emptyList()
)

