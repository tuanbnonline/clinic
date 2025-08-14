package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_user_site")
class UserSite(
    var userId: UUID? = null,
    var siteId: UUID? = null,
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
) : ICategory {
}