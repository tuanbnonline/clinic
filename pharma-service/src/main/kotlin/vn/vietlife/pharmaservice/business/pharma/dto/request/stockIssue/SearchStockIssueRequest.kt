package vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue

import vn.vietlife.pharmaservice.business.constant.StockForecastStatus
import java.time.LocalDate


data class SearchStockIssueRequest(
    var storageId: Long? = null,
    var pharmaType: Long? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var fromApproveDate: LocalDate? = null,
    var toApproveDate: LocalDate? = null,
    var isActive: Boolean? = null,
    var status: StockForecastStatus? = null,
    var code: String? = null,
) {
}
