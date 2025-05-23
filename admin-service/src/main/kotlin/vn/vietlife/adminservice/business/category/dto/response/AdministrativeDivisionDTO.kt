package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.AdministrativeDivision
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.AdministrativeDivision}
 */
data class AdministrativeDivisionDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdatedAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val type: AdministrativeDivision.Type? = null,
    val code: String? = null,
    val name: String? = null,
    val parentId: Long? = null,
    val parentName: String? = null,
    val shortName: String? = null,
    val fullName: String? = null,
    val path: String? = null,
    val isActive: Boolean = false,
    val isDeleted: Boolean = false
) : Serializable