package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

interface StockForecastingsProjection {
    fun getId(): Long?
    fun getCode(): String?
    fun getStockPeriodId(): Long?
    fun getStockPeriodValue(): String?
    fun getDate(): LocalDate?
    fun getTime(): LocalTime?
    fun getPurposeId(): Long?
    fun getStorageOrder(): Long?
    fun getStorageOrderName(): String?
    fun getEmployeeOrder(): Long?
    fun getEmployeeOrderName(): String?
    fun getPharmaType(): Long?
    fun getPharmaTypeName(): String?
    fun getStatus(): Int?
    fun getSuggestionDate(): LocalDate?
    fun getApproveId(): Long?
    fun getApproveName(): String?
    fun getApproveDate(): LocalDate?
    fun getApproveTime(): LocalTime?
    fun getNote(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): Long?
    fun getCreatedByName(): String?

}