package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "system", name = "sys_user_role")
class UserRole(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
    var userId: UUID? = null,
    var siteId: UUID? = null,
    var roleId: UUID? = null,
) : ICategory