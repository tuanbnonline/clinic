package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.AdministrativeDivision
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.AdministrativeDivision}
 */
data class AdministrativeDivisionDTO(
    val id: UUID? = null,
    val type: AdministrativeDivision.Type? = null,
    val code: String? = null,
    val name: String? = null,
    val parentId: UUID? = null,
    val parentName: String? = null,
    val shortName: String? = null,
    val fullName: String? = null,
    val path: String? = null,
    val isActive: Boolean = false,
    val isDeleted: Boolean = false
) : Serializable