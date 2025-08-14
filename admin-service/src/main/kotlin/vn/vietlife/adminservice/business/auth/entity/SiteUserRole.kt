package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_site_user_role")
data class SiteUserRole(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var userId: UUID? = null,
    var roleId: UUID? = null,
) {
}