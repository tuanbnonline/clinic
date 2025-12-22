package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "service_insurance")
class ServiceInsurance(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var insuranceId: UUID? = null,
    var feeId: UUID? = null,
    var totalInsuranceAmount: BigDecimal? = null,
    var status: Boolean? = false,
) : BaseEntity()