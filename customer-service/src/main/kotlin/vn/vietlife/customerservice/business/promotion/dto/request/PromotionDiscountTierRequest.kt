package vn.vietlife.customerservice.business.promotion.dto.request

import jakarta.validation.Valid
import org.jetbrains.annotations.NotNull
import java.util.*

data class PromotionDiscountTierRequest(
    var promotionId: UUID,
    @field:Valid
    var discountTiers: List<PromotionDiscountTierItem> = emptyList(),
) {

}

class PromotionDiscountTierItem(
    var id: UUID? = null,
    @field:NotNull
    var promotionId: UUID,
    @field:NotNull
    var serviceGroupId: UUID,
    @field:NotNull
    var fromItemIndex: Int = 1,
    @field:NotNull
    var toItemIndex: Int = 1,
    @field:NotNull
    var discountPercent: Double = 0.0,
    var isDeleted: Boolean = false,
)