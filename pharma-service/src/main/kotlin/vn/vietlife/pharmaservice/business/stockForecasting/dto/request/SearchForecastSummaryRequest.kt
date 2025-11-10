package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import java.util.*

data class SearchForecastSummaryRequest(
    var storageId: UUID,
    var storageRequestId: UUID? = null,
    var periodId: UUID,
    var pharmaTypeId: UUID,
    var inEditView: Boolean = false,
)
