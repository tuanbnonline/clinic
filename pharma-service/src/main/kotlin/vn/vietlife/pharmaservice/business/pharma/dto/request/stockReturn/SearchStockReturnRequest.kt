package vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*


data class SearchStockReturnRequest(
    var storageOutId: UUID? = null,
    var storageInId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var status: StockDocumentStatus? = null,

    var purposeId: UUID? = null,
) {
}
