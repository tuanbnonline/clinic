package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_action")
class Action(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    override var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : ICategory, ICategoryHasCode {
}

