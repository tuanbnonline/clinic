package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import java.util.*

interface StockForecastingSummary {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getForecastQuantity(): Double?
    fun getApprovedQuantity(): Double?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
}