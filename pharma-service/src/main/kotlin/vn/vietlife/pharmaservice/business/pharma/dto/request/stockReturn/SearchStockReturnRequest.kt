package vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import java.time.LocalDate


data class SearchStockReturnRequest(
    var storageOutId: Long? = null,
    var storageInId: Long? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var status: StockDocumentStatus? = null,

    var purposeId: Long? = null,
) {
}
