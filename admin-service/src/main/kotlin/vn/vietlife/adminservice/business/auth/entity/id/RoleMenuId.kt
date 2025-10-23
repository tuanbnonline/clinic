package vn.vietlife.adminservice.business.auth.entity.id

import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.*

@Embeddable
class RoleMenuId(
    val roleId: UUID,
    val menuId: UUID
) : Serializable