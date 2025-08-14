package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_user_role")
class UserRole(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
    var userId: UUID? = null,
    var siteId: UUID? = null,
    var roleId: UUID? = null,
) : ICategory {
}