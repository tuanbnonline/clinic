package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.entity.ICategory

@Entity
@Table(name = "sys_resource")
class Resource(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var tableName: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : ICategory {
}

