package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.core.constant.admin.PeriodType
import java.time.LocalDate
import java.util.*

interface StockPeriodProjection {
    fun getId(): UUID?
    fun getValue(): String?
    fun getName(): String?
    fun getType(): PeriodType?
    fun getStartDate(): LocalDate?
    fun getEndDate(): LocalDate?
}