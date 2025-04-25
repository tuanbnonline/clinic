package vn.vietlife.adminservice.business.category.configcategory.dto

/**
 * Projection for {@link vn.vietlife.adminservice.business.category.config_ui.entity.ConfigUI}
 */
interface ConfigCategoryProjection {
    val id: Long?
    val code: String?
    val icon: String?
    val isActive: Boolean?
    val label: String?
}
