package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import vn.vietlife.adminservice.business.auth.entity.id.UserMenuPermissionId

@Entity
@Table(name = "user_role_permission")
@Immutable
data class UserRolePermission(
    @EmbeddedId
    val id: UserMenuPermissionId,
) {
}