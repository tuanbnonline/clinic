package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(name = "service_insurance")
class ServiceInsuranceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var registerCode: String? = null,
    var registerServiceId: UUID? = null,
    var serviceId: UUID? = null,
    var insuranceRate: BigDecimal? = null,
    var insuranceAmount: BigDecimal? = null,
) : BaseEntity()