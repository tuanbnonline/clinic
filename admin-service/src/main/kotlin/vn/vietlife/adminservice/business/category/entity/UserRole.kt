package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_user_role")
class UserRole(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long?,
    var userId: Long? = null,
    var roleId: String? = null,
) : ICategory {
}