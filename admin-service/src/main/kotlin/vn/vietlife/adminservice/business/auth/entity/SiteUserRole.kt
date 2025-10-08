package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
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
)