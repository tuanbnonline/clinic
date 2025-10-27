package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.core.constant.admin.PeriodType
import java.time.LocalDate

data class SearchStockPeriodRequestDTO(
    val type: PeriodType? = null,
    var value: String? = null,
    var name: String? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
)