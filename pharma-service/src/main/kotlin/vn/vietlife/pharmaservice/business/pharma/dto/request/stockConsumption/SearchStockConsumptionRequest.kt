package vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.time.LocalDate

data class SearchStockConsumptionRequest(
    var storageOutId: Long? = null,
    var code: String? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var status: StockDocumentStatus? = null,
    @JsonIgnore
    var purposeId: Long? = null,
) {
}