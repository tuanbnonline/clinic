package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "voucher_history")
class VoucherHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var voucherSerialId: UUID? = null,
    var serial: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var date: LocalDate? = null,
    var paymentId: UUID? = null,
    var total: BigDecimal? = null,
    var payment: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var isDeleted: Boolean? = false,

) : BaseEntity()