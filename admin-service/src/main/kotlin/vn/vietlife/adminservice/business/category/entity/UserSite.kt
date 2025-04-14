package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_user_site")
class UserSite(
    var userId: Long? = null,
    var siteId: Long? = null,
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long?,
) : ICategory {
}