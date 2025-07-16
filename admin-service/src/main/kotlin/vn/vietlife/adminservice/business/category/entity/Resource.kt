package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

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

