package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@ResourceDef(code = "PHARMA_UNIT_CONVERSION", name = "Chuyển đổi đơn vị dược")
@Entity
@Table(schema = "system", name = "sys_pharma_unit_conversion")
@ErrorCode("PUC")
class PharmaUnitConversion(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    //Level sẽ bắt đầu từ 0
    @field:Min(1)
    var level: Int = 1,
    @field:NotNull
    var sourceUnit: UUID? = null,
    var destinationUnit: UUID? = null,
    var conversionRate: Double? = null,
) : BaseEntity() {
}