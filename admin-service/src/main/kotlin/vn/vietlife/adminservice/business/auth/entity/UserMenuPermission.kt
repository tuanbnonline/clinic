package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import vn.vietlife.adminservice.business.auth.entity.id.UserMenuPermissionId

@Entity
@Table(schema = "system", name = "user_menu_permission")
@Immutable
data class UserMenuPermission(
    @EmbeddedId
    val id: UserMenuPermissionId,
)