package vn.vietlife.adminservice.business.auth.entity.id

import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.*

@Embeddable
data class UserRolePermissionId(
    val siteId: UUID? = null,
    val userId: UUID? = null,
    val roleId: UUID? = null,
    val permissionId: UUID? = null,
) : Serializable {
}