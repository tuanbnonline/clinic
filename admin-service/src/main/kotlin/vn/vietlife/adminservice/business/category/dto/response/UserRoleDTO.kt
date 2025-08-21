package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.UserRole
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserRole}
 */
data class UserRoleDTO(
    var id: UUID? = null,
    var userId: UUID? = null,
    var userName: String? = null,
    var roleId: UUID? = null,
    var roleName: String? = null,
) : Serializable {
    constructor(c: UserRole, userName: String?, roleName: String?) : this(
        id = c.id,
        userId = c.userId,
        userName = userName,
        roleId = c.roleId,
        roleName = roleName,
    )
}