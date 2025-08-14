package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import java.time.LocalDate
import java.util.*

data class SearchSatelliteSummaryList(
    var periodId: UUID? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockForecastingTotalStatus? = null,
    var approveDateFrom: LocalDate? = null,
    var approveDateTo: LocalDate? = null,

    @JsonIgnore
    var isSatelliteSummary: Boolean = true,
)
