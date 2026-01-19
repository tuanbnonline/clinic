package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface StockForecastingDetailProjection {
    fun getId(): UUID?
    fun getStockForecastingId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getPlanning(): Double?
    fun getQuantity(): Double?
    fun getStockAmount(): Double?
    fun getStockBase(): Double?
    fun getUsedQuantity(): Double?
    fun getQuantityApproved(): Double?
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdatedBy(): String?
    fun getLatestSupplier(): UUID?
    fun getLatestSupplierName(): String?
    fun getLatestPrice(): BigDecimal?
    fun getSubjunctiveAmount(): BigDecimal?
}