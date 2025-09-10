package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

data class SearchPromotionProgramDTO(
    var programName: String? = null,
    var isActive: Boolean? = null,
    var siteId: UUID? = null,
    var typeId: String? = null,
    var programId: UUID? = null,
)