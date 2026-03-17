package vn.vietlife.customerservice.business.promotion.dto.projection

import java.util.*

interface PromotionDiscountTierProjection {
    var id: UUID?
    var promotionId: UUID?
    var serviceGroupId: UUID?
    var serviceGroupName: String?

    var pharmaGroupId: UUID?
    var pharmaGroupName: String?
    var fromItemIndex: Int?
    var toItemIndex: Int?
    var discountPercent: Double?

}