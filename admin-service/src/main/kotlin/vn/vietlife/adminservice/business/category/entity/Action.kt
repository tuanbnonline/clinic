package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "ACTION", name = "Hành động")
@Entity
@Table(schema = "system", name = "sys_action")
class Action(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    @Column(unique = true)
    override var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : ICategory, ICategoryHasCode

