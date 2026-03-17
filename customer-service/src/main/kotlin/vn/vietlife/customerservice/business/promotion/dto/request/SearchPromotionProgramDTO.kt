package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDate
import java.util.*

data class SearchPromotionProgramDTO(
    var programName: String? = null,
    var isActive: Boolean? = null,
    var siteId: UUID? = null,
    var typeId: UUID? = null,
    var programId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var promotionTypeCode: String? = null,
)