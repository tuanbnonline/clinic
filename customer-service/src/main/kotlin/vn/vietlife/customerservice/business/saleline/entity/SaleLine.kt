package vn.vietlife.customerservice.business.saleline.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.UUID

@ResourceDef(code = "SALE_LINE", name = "Tuyến kinh doanh")
@Entity
@Table(schema = "hms", name = "sale_line")
class SaleLine(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var type: UUID? = null, //category_id
    var level: UUID? = null, //sale_line_level_id
    var employeeId: UUID? = null, //employee_id
    var managerId: UUID? = null, //employee_id
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()


