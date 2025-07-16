package vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import java.time.LocalDate

data class SearchStockDrugDisposalRequest(
    var storageOutId: Long? = null,
    var code: String? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var status: StockDocumentStatus? = null,
    var purposeId: Long? = null,
) {
}
