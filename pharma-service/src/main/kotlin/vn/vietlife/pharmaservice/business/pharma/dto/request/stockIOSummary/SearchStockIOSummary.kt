package vn.vietlife.pharmaservice.business.pharma.dto.request.stockIOSummary

import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.*

data class SearchStockIOSummary(
    @field:NotNull
    var storageId: UUID,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var pharmaType: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
)
