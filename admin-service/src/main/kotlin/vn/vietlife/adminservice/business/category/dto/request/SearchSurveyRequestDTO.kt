package vn.vietlife.adminservice.business.category.dto.request

data class SearchSurveyRequestDTO(
    val keyword: String? = null,
    val isActive: Boolean? = null,
)
