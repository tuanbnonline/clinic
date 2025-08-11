package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "hms_fee_method")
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
    var transactionRef: String? = null,
    var accountNumber: String? = null,
    var bankId: UUID? = null,
) : BaseEntity() {
}
