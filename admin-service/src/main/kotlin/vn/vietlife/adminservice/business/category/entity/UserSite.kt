package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "system", name = "sys_user_site")
class UserSite(
    var userId: UUID? = null,
    var siteId: UUID? = null,
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
) : ICategory