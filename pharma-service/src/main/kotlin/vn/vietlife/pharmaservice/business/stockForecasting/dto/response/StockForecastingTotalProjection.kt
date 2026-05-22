package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

interface StockForecastingTotalProjection {
    fun getId(): UUID?
    fun getType(): StockForecastingTotalType?
    fun getCode(): String?
    fun getStockPeriodId(): UUID?
    fun getStockPeriodValue(): String?
    fun getStorageId(): UUID?
    fun getDate(): LocalDate?
    fun getTime(): LocalTime?
    fun getEmployeeId(): UUID?
    fun getEmployeeName(): String?
    fun getPharmaType(): UUID?
    fun getPharmaTypeName(): String?
    fun getStatus(): StockForecastingTotalStatus?
    fun getApproveId(): UUID?
    fun getApproveName(): String?
    fun getApproveDate(): LocalDate?
    fun getApproveTime(): LocalTime?
    fun getNote(): String?

}