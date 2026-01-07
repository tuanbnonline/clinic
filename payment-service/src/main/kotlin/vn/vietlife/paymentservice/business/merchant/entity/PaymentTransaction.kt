package vn.vietlife.paymentservice.business.merchant.entity

import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.Type
import org.hibernate.type.SqlTypes
import vn.vietlife.core.config.enum.PaymentTransactionStatusEnumType
import vn.vietlife.core.config.enum.PaymentTransactionTypeEnumType
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(
    schema = "hms", name = "payment_transaction",
)
class PaymentTransaction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    @Column(columnDefinition = "hms.payment_transaction_type")
    @Type(PaymentTransactionTypeEnumType::class)
    var type: PaymentTransactionType = PaymentTransactionType.SERVICE,
    var refId: UUID? = null,
    @Column(columnDefinition = "hms.payment_transaction_status")
    @Type(PaymentTransactionStatusEnumType::class)
    var status: PaymentTransactionStatus = PaymentTransactionStatus.CREATED,

    var time: LocalDateTime = LocalDateTime.now(),

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    var data: JsonNode? = null,
) {
}