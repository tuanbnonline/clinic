package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

interface StockForecastingsProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getStockPeriodId(): UUID?
    fun getStockPeriodValue(): String?
    fun getDate(): LocalDate?
    fun getTime(): LocalTime?
    fun getPurposeId(): UUID?
    fun getStorageOrder(): UUID?
    fun getStorageOrderName(): String?
    fun getStorageRequested(): UUID?
    fun getStorageRequestedName(): String?
    fun getEmployeeOrder(): UUID?
    fun getEmployeeOrderName(): String?
    fun getPharmaType(): UUID?
    fun getPharmaTypeName(): String?
    fun getStatus(): StockForecastStatus?
    fun getSuggestionDate(): LocalDate?
    fun getApproveId(): UUID?
    fun getApproveName(): String?
    fun getApproveDate(): LocalDate?
    fun getApproveTime(): LocalTime?
    fun getNote(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): UUID?
    fun getCreatedByName(): String?
    fun getSupplierId(): UUID?
    fun getSupplierName(): String?
}