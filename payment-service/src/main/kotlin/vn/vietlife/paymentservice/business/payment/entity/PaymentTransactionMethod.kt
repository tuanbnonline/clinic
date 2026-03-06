package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PaymentTransactionMethodStatusEnumType
import vn.vietlife.core.config.enum.PaymentTransactionMethodTypeEnumType
import vn.vietlife.core.constant.payment.PaymentTransactionMethodStatus
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(
    schema = "hms", name = "payment_transaction_method",
)
@EntityListeners(HasSiteIdEntityListener::class)
class PaymentTransactionMethod(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(columnDefinition = "hms.payment_transaction_method_status")
    @Type(PaymentTransactionMethodStatusEnumType::class)
    var status: PaymentTransactionMethodStatus = PaymentTransactionMethodStatus.CREATED,


    @Column(columnDefinition = "hms.payment_transaction_method_type")
    @Type(PaymentTransactionMethodTypeEnumType::class)
    var methodType: PaymentTransactionMethodType = PaymentTransactionMethodType.CASH,
    var paymentTransactionId: UUID? = null,

    var amount: BigDecimal? = null,

    //QR
    var qrCode: String? = null,
    var expireAt: LocalDateTime? = null,
    var referenceLabelCode: String? = null,
    var referenceLabelTime: LocalDateTime? = null,
//    var bankType: BankType = BankType.MB,
    var bankType: BankType? = null,
) : BaseEntity() {
}