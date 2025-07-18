package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_site_user_role")
data class SiteUserRole(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var userId: Long? = null,
    var roleId: Long? = null,
) {
}