package vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import java.time.LocalDate

data class SearchStockTransferRequest(
    var storageOutId: Long? = null,
    var storageInId: Long? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var purposeId: Long? = null,
    var status: StockDocumentStatus? = null,
)
