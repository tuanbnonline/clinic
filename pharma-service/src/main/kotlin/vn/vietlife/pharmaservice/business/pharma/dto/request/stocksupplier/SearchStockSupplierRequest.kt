package vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.util.*

data class SearchStockSupplierRequest(
    var keyword: String? = null,
    var status: StockDocumentStatus? = null,
    var isActive: Boolean? = null,
    @JsonIgnore
    var purposeIds: List<UUID>? = null,
    @JsonIgnore
    var storageId: UUID? = null,
)
