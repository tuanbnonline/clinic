package vn.vietlife.adminservice.business.auth.entity.id

import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.*

@Embeddable
class RolePermissionId(
    val roleId: UUID,
    val permissionId: UUID
) : Serializable