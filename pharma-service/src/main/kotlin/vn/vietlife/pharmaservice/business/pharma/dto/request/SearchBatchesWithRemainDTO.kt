package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.util.*

data class SearchBatchesWithRemainDTO(
    val keyword: String? = null,
    val pharmaId: UUID? = null,
    val storageId: UUID? = null,
)
