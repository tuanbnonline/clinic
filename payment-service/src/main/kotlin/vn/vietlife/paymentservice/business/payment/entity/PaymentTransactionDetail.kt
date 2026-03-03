package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.util.*


//Lưu chi tiết của transaction
@Entity
@Table(
    schema = "hms", name = "payment_transaction_detail",
)
class PaymentTransactionDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var paymentTransactionId: UUID? = null,
    var serviceId: UUID? = null,
    var amount: BigDecimal? = null,

    ) {
}