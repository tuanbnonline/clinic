package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_user_role")
class UserRole(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long?,
    var userId: Long? = null,
    var siteId: Long? = null,
    var roleId: Long? = null,
) : ICategory {
}