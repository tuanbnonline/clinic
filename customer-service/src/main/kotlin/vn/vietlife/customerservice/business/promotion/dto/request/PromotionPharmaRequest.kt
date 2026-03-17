package vn.vietlife.customerservice.business.promotion.dto.request

import vn.vietlife.customerservice.business.promotion.entity.PromotionPharma
import java.util.*

data class PromotionPharmaRequest(
    var programId: UUID,
    var pharmas: List<PromotionPharma> = emptyList(),
)

