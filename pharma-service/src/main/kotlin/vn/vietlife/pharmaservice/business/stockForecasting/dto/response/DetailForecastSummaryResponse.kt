package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

data class DetailForecastSummaryResponse(
    val stockForecasts: List<StockForecastingsProjection>,
    val forecastDetails: List<StockForecastingSummaryDetail>

)
