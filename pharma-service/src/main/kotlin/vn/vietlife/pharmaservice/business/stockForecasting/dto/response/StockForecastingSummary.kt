package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

interface StockForecastingSummary {
    fun getPharmaId(): Long?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getForecastQuantity(): Long?
    fun getUnitId(): Long?
    fun getUnitName(): String?
}