package vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction

import com.fasterxml.jackson.databind.JsonNode
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class PaymentTransactionRequest(
    var code: String? = null,
    var type: PaymentTransactionType = PaymentTransactionType.SERVICE,
    var stockDocumentId: UUID? = null,
    var registerId: UUID? = null,
    var status: PaymentTransactionStatus = PaymentTransactionStatus.PENDING,

    var time: LocalDateTime = LocalDateTime.now(),
//Tong cac lan thanh toan phai >= số này
    var totalAmount: BigDecimal,

    var data: JsonNode? = null,
)
