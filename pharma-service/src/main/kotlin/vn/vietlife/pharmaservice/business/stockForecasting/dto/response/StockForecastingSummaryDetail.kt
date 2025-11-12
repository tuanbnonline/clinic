package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import java.util.*

interface StockForecastingSummaryDetail {
    fun getStorageId(): UUID?
    fun getStorageName(): String?

    fun getStockForecastCode(): String?
    fun getStockForecastId(): UUID?
    fun getForecastQuantity(): Double?
    fun getStockQuantity(): String?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
}