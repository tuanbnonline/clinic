package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_method")
class HmsFeeMethod(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var feeId: Long? = null,
    var feeMethodId: Long? = null,
    var feeDate: LocalDate? = null,
    var feeTime: LocalDateTime? = null,
    var feeCash: BigDecimal? = null,
    var transactionRef: String? = null,
    var accountNumber: String? = null,
    var bankId: Long? = null,
) : BaseEntity() {
}
