package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import vn.vietlife.pharmaservice.business.constant.StockForecastStatus
import java.time.LocalDate
import java.util.*


data class SearchForecastingRequest(
    var storageId: UUID? = null,
    var pharmaType: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var fromApproveDate: LocalDate? = null,
    var toApproveDate: LocalDate? = null,
    var isActive: Boolean? = null,
    var status: StockForecastStatus? = null,
    var code: String? = null,
) {
}
