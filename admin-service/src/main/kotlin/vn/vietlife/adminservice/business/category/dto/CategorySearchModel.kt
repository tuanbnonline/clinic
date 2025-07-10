package vn.vietlife.adminservice.business.category.dto

data class CategorySearchModel(
    val ids: Set<Long>? = null,
    val groupCode: String? = null,
    val code: String? = null,
) {
}