package vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.*

data class PendingSatellitePharmacySearch(
    val code: String? = null,

    @JsonIgnore
    var storageId: UUID? = null,
    @JsonIgnore
    var siteId: UUID? = null,
    @JsonIgnore
    var provinceId: UUID? = null,
    @JsonIgnore
    var purposeId: List<UUID>? = null,
)
