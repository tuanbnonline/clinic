package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_method")
class HmsFeeMethod(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var feeId: UUID? = null,
    var feeMethodId: UUID? = null,
    var feeDate: LocalDate? = null,
    var feeTime: LocalDateTime? = null,
    var feeCash: BigDecimal? = null,
    var amountForPaymentMethod: BigDecimal? = null,
    var transactionRef: String? = null,
    var accountNumber: String? = null,
    var bankId: UUID? = null,
) : BaseEntity()
