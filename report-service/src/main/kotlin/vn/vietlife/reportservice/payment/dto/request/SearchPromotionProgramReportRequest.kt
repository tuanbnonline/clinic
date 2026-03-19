package vn.vietlife.reportservice.payment.dto.request

import java.time.LocalDate
import java.util.UUID

data class SearchPromotionProgramReportRequest(
    var promotionProgramId: UUID? = null,
    var groupService: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,

) {
    fun normalize(): SearchPromotionProgramReportRequest = apply {
    }

}