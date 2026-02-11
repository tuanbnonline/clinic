package vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy

import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.LocalDate
import java.util.*

data class SatellitePharmacySearch(
    val code: String? = null,

    @JsonIgnore
    var storageId: UUID? = null,
    @JsonIgnore
    var siteId: UUID? = null,
    @JsonIgnore
    var provinceId: UUID? = null,
    @JsonIgnore
    var purposeIds: List<UUID>? = null,
    var phoneNumber: String? = null,
    var address: String? = null,
    var keyword: String? = null,
    var presCode: String? = null,
    var registerCode: String? = null,
    var patientName: String? = null,
    var isActive: Boolean? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
)
