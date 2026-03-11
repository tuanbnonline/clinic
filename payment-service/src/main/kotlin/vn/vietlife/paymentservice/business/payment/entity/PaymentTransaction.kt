package vn.vietlife.paymentservice.business.payment.entity

import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.Type
import org.hibernate.type.SqlTypes
import vn.vietlife.core.config.enum.PaymentTransactionStatusEnumType
import vn.vietlife.core.config.enum.PaymentTransactionTypeEnumType
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*


//Lần thanh toán tổng
@Entity
@Table(
    schema = "hms", name = "payment_transaction",
)
@EntityListeners(HasSiteIdEntityListener::class)
class PaymentTransaction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var registerId: UUID? = null,
    override var siteId: UUID? = null,

    @Column(columnDefinition = "hms.payment_transaction_type")
    @Type(PaymentTransactionTypeEnumType::class)
    var type: PaymentTransactionType = PaymentTransactionType.SERVICE,
    var stockDocumentId: UUID? = null,
    @Column(columnDefinition = "hms.payment_transaction_status")
    @Type(PaymentTransactionStatusEnumType::class)
    var status: PaymentTransactionStatus = PaymentTransactionStatus.PENDING,

    var time: LocalDateTime = LocalDateTime.now(),
    //Tong cac lan thanh toan phai >= số này
    var totalAmount: BigDecimal? = null,

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    var data: JsonNode? = null,


    ) : HasSiteIdEntity, BaseEntity() {
}