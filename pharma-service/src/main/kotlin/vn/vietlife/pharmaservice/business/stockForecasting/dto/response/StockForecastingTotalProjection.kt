package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import java.time.LocalDate
import java.time.LocalTime

interface StockForecastingTotalProjection {
    fun getId(): Long?
    fun getType(): StockForecastingTotalType?
    fun getCode(): String?
    fun getStockPeriodId(): Long?
    fun getStockPeriodValue(): String?
    fun getStorageId(): Long?
    fun getDate(): LocalDate?
    fun getTime(): LocalTime?
    fun getEmployeeId(): Long?
    fun getPharmaType(): Long?
    fun getPharmaTypeName(): String?
    fun getStatus(): StockForecastingTotalStatus?
    fun getApproveId(): Long?
    fun getApproveName(): String?
    fun getApproveDate(): LocalDate?
    fun getApproveTime(): LocalTime?
    fun getNote(): String?

}