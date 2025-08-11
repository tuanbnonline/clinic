package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

interface StockForecastingSummaryDetail {
    fun getStorageId(): Long?
    fun getStorageName(): String?

    fun getStockForecastCode(): String?
    fun getStockForecastId(): Long?
    fun getForecastQuantity(): Long?
    fun getStockQuantity(): String?
    fun getPharmaId(): Long?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
}