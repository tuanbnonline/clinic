package vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*

data class SearchStockTransferRequest(
    var storageOutId: UUID? = null,
    var storageInId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var purposeId: UUID? = null,
    var status: StockDocumentStatus? = null,
)
