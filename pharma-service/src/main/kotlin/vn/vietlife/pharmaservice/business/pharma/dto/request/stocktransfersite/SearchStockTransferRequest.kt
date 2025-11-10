package vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*

data class SearchStockTransferSiteRequest(
    var storageOutId: UUID? = null,
    var storageInId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var purposeId: UUID? = null,
    var status: StockDocumentStatus? = null,
)
