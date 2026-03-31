package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "INSURANCE_PAYMENT", name = "Thông tin thanh toán công nợ BHTN")
@Entity
@Table(schema = "hms", name = "insurance_payment")
class InsurancePayment (
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var registerCode: String? = null,
    var insuranceId: UUID? = null,
    var typeReturn: UUID? = null,
    var totalInsuranceAmount: BigDecimal? = null,
    var paidAmount: BigDecimal? = null,
    var paymentDate: LocalDateTime? = null,
    var paymentMethod: UUID? = null,
    var feeReturnMethod: UUID? = null,
    var leftOver: BigDecimal? = null,
    var note: String? = null,
    var status: Boolean? = false,
)