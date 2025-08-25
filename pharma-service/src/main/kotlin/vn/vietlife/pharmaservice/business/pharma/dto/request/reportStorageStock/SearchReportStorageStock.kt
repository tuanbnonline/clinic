package vn.vietlife.pharmaservice.business.pharma.dto.request.reportStorageStock

import jakarta.validation.constraints.NotBlank
import java.time.LocalDate
import java.util.*

data class SearchReportStorageStock(
    @field:NotBlank
    var storageId: UUID,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var keyword: String? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
)
