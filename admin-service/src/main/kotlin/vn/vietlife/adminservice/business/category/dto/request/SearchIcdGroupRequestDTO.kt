package vn.vietlife.adminservice.business.category.dto.request

data class SearchIcdGroupRequestDTO(
    val keyword: String? = null,
    val name: String? = null,
    val code: String? = null,
)
