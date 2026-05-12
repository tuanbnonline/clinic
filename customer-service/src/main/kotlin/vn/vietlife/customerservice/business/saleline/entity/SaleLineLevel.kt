package vn.vietlife.customerservice.business.saleline.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.UUID

@ResourceDef(code = "SALE_LINE_LEVEL", name = "Cấp tuyến kinh doanh")
@Entity
@Table(schema = "hms", name = "sale_line_level")
class SaleLineLevel(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var level: Int? = null,
    var name: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()


