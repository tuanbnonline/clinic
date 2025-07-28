package vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus

data class SearchStockSupplierRequest(
    var keyword: String? = null,
    var status: StockDocumentStatus? = null,
    var isActive: Boolean? = null,
    @JsonIgnore
    var purposeId: Long? = null,
)
