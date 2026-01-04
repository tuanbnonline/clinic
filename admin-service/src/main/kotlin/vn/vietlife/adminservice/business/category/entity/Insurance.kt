package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@ResourceDef(code = "INSURANCE", name = "Bảo hiểm")
@Entity
@Table(schema = "system", name = "sys_insurance")
class Insurance(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var shortName: String? = null,
    var rate: BigDecimal? = null,
    var type: Boolean? = false,
    var description: String? = null,
    var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity()