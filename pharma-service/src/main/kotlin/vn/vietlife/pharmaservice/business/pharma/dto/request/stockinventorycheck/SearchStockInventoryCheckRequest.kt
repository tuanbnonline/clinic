package vn.vietlife.pharmaservice.business.pharma.dto.request.stockinventorycheck

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*

data class SearchStockInventoryCheckRequest(
    var storageOutId: UUID? = null,
    var code: String? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var status: StockDocumentStatus? = null,
    var purposeId: UUID? = null,
    var purposeIds: List<UUID> = listOf(),
)
