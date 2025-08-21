package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchIcdRequestDTO(
    val groupIcd: UUID? = null,
    val keyword: String? = null,
    val name: String? = null,
    val code: String? = null,
)
