package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

data class SearchPromotionDiscountTierRequest(
    val promotionId: UUID? = null,
    val serviceGroupId: UUID? = null,
    val pharmaGroupId: UUID? = null,
)
