package vn.vietlife.adminservice.business.auth.entity.id

import jakarta.persistence.Embeddable
import java.io.Serializable

@Embeddable
data class UserRolePermissionId(
    val siteId: Long? = null,
    val userId: Long? = null,
    val roleId: Long? = null,
    val permissionId: Long? = null,
) : Serializable {
}