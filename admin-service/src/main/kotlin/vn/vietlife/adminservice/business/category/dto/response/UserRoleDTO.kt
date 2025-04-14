package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserRole}
 */
data class UserRoleDTO(
    var id: Long? = null,
    var userId: Long? = null,
    var userName: Long? = null,
    var roleId: Long? = null,
    var roleName: String? = null,
) : Serializable