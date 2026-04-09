package vn.vietlife.adminservice.business.category.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.*

data class SearchStoragePeriodBeginningRequestDTO(
    var storageId: UUID? = null,
    var stockPeriodId: UUID? = null,
    @JsonIgnore
    var storageIds: List<UUID> = emptyList(),
)