package vn.vietlife.pharmaservice.business.pharma.dto.request.stockreturn

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*


data class SearchStockReturnRequest(
    var storageOutId: UUID? = null,
    var storageOutIds: List<UUID>? = emptyList(),
    var storageInId: UUID? = null,
    var storageInIds: List<UUID>? = emptyList(),
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var status: StockDocumentStatus? = null,

    @JsonIgnore
    var siteId: UUID? = null,
    var purposeId: UUID? = null,
)
