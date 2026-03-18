package vn.vietlife.pharmaservice.business.pharma.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.LocalDate
import java.util.*

data class SearchStockDocumentPresDTO(
    var keyword: String? = null,
    var presCode: String? = null,
    var stockCode: String? = null,
    var registerCode: String? = null,
    var patientName: String? = null,
    var isActive: Boolean? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    @JsonIgnore
    var purposeId: UUID? = null,
    @JsonIgnore
    var purposeIds: List<UUID>? = null,
    var storageId: UUID? = null,
    var phoneNumber: String? = null,
    var address: String? = null,
    var siteId: UUID? = null,
)
