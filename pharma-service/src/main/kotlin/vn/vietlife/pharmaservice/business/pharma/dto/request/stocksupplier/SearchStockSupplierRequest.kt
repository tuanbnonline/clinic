package vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*

data class SearchStockSupplierRequest(
    var keyword: String? = null,
    var status: StockDocumentStatus? = null,
    var isActive: Boolean? = null,
    @JsonIgnore
    var purposeIds: List<UUID>? = null,
    var storageId: UUID? = null,
    var storageIds: List<UUID> = emptyList(),
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var supplierId: UUID? = null,
)
