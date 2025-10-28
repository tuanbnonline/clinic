package vn.vietlife.adminservice.business.category.dto.request

import java.util.UUID

data class SearchStoragePeriodBeginningRequestDTO(
    var storageId: UUID? = null,
    var stockPeriodId: UUID? = null,
)