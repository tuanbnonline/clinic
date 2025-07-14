package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import java.time.LocalDateTime

interface StockForecastingDetailProjection {
    fun getId(): Long?
    fun getStockForecastingId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getPlanning(): Int?
    fun getQuantity(): Double?
    fun getStockAmount(): Int?
    fun getStockBase(): Int?
    fun getUsedQuantity(): Int?
    fun getQuantityApproved(): Int?
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdatedBy(): String?
}