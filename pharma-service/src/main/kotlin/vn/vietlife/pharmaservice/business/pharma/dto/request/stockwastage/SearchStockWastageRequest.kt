package vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate
import java.util.*

data class SearchStockWastageRequest(
    var storageOutId: UUID? = null,
    var storageOrderId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    @JsonIgnore
    var purposeId: UUID? = null,
    var status: StockDocumentStatus? = null,
    var serviceId: UUID? = null,
    var userOrderId: UUID? = null,
    @JsonIgnore
    var storageOutIds: List<UUID>? = emptyList(),
    @JsonIgnore
    var storageOrderIds: List<UUID>? = emptyList(),

    @JsonIgnore
    var siteId: UUID? = null,

    )
