package vn.vietlife.pharmaservice.business.pharmaStandard.dto.request

import java.util.*

data class SearchStoragePharmaStandardRequest(
    val keyword: String? = null,
    val storageId: UUID? = null,
    val name: String? = null,
    val id: UUID? = null,
)

