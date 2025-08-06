package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

data class SearchForecastSummaryRequest(
    var storageId: Long,
    var periodId: Long,
    var pharmaTypeId: Long,
    var inEditView: Boolean = false,
)
