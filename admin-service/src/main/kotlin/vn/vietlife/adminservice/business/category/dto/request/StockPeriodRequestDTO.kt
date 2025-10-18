package vn.vietlife.adminservice.business.category.dto.request


import vn.vietlife.adminservice.constant.PeriodType
import java.time.LocalDate
import java.util.UUID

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
