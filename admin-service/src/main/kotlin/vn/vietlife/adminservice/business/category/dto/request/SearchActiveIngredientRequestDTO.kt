package vn.vietlife.adminservice.business.category.dto.request

data class SearchActiveIngredientRequestDTO(
    var keyword: String? = null,
    var code: String? = null,
    var name: String? = null,
) {
}