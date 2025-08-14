package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.util.*

data class SearchBatchOrdered(
    val pharmaId: UUID,
    val storageId: UUID,
)
