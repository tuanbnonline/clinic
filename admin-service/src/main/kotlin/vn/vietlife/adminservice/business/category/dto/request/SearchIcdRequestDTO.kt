package vn.vietlife.adminservice.business.category.dto.request

data class SearchIcdRequestDTO(
    val groupIcd: Long? = null,
    val keyword: String? = null,
    val name: String? = null,
    val code: String? = null,
)
