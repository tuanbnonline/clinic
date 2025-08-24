package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.util.*

data class SearchPharmaWithRemainDTO(
    val keyword: String? = null,
    val name: String? = null,
    val storageId: UUID? = null,
    val pharmaId: UUID? = null,
)
