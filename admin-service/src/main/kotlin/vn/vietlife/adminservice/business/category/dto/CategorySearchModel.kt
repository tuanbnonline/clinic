package vn.vietlife.adminservice.business.category.dto

import java.util.*

data class CategorySearchModel(
    val ids: Set<UUID>? = null,
    val groupCode: String? = null,
    val code: String? = null,
) {
}