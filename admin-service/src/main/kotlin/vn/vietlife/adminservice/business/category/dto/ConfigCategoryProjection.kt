package vn.vietlife.adminservice.business.category.dto

import java.util.*

/**
 * Projection for {@link vn.vietlife.adminservice.business.category.config_ui.entity.ConfigUI}
 */
interface ConfigCategoryProjection {
    val id: UUID?
    val code: String?
    val icon: String?
    val isActive: Boolean?
    val label: String?
}
