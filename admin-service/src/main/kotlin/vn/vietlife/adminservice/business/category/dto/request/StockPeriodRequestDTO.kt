package vn.vietlife.adminservice.business.category.dto.request


import vn.vietlife.core.constant.admin.PeriodType
import java.time.LocalDate
import java.util.*

data class StockPeriodRequestDTO(
    var id: UUID? = null,
    var value: String? = null,

    var name: String? = null,

    var type: PeriodType,

    var year: Int? = null,

    var month: Int? = null,
    var quarter: Int? = null,

    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null
)
