package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "RESOURCE", name = "Đối tượng nghiệp vụ")
@Entity
@Table(
    schema = "system", name = "sys_resource", uniqueConstraints = [
        UniqueConstraint(
            columnNames = ["code", "schema_name", "owner_service"]
        )
    ]
)
class Resource(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var tableName: String? = null,
    var schemaName: String? = null,
    var ownerService: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
) : ICategory

