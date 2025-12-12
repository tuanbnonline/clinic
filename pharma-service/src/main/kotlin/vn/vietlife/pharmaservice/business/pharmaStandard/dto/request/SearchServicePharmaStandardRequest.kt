package vn.vietlife.pharmaservice.business.pharmaStandard.dto.request

import java.util.*

data class SearchServicePharmaStandardRequest(
    val keyword: String? = null,
    val serviceId: UUID? = null,
    val name: String? = null,
    val id: UUID? = null,
    val isActive: Boolean? = null,
)

