package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@ResourceDef(code = "SERVICE_ADDITIONAL_FEE", name = "Phí bổ sung dịch vụ")
@Entity
@Table(schema = "system", name = "sys_service_additional_fee")
class ServiceAdditionalFee(
    @Id
    var id: UUID? = null,
    var serviceId: UUID? = null,
    var step: Int? = null,
    var additionalFee: BigDecimal? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()