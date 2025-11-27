package vn.vietlife.pharmaservice.business.pharma.dto.request.stockiodetail

import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.*

data class SearchStockIODetail(
    @field:NotNull
    var storageId: UUID,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var pharmaType: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var batchNumber: String? = null,
    var keyword: String? = null,
)
