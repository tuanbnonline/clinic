package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.entity.ICategory
import java.util.*

@Entity
@Table(schema = "system", name = "sys_resource")
class Resource(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var table: String? = null,
    var schema: String? = null,
    var ownerService: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : ICategory

