package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "service_insurance_detail")
class ServiceInsuranceDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var serviceInsuranceId: UUID? = null,
    var registerId: UUID? = null,
    var registerServiceId: UUID? = null,
    var serviceId: UUID? = null,
    var insuranceRate: BigDecimal? = null,
    var insuranceAmount: BigDecimal? = null,
) : BaseEntity()