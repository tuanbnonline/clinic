package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDate
import java.util.UUID

data class PromotionUsageLogSearchRequest(
    var promotionId: UUID?,
    var keyword: String?,
    var usageTimeFrom: LocalDate?,
    var usageTimeTo: LocalDate?
)
