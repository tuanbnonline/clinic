package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.NotNull
import java.util.*

data class SearchStoragePharmaRequest(
    var keyword: String? = null,
    @field:NotNull
    var storageId: UUID? = null,
    @field:NotNull
    var siteId: UUID? = null,
    var pharmaTypeId: UUID? = null,
    var pharmaId: UUID? = null,
)
