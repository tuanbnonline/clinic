package vn.vietlife.utils.feign.dto.response.payment

import com.fasterxml.jackson.databind.JsonNode
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class PaymentTransactionFeignResponse(
    var id: UUID? = null,
    var code: String? = null,
    var siteId: UUID? = null,
    var type: PaymentTransactionType = PaymentTransactionType.SERVICE,
    var stockDocumentId: UUID? = null,
    var status: PaymentTransactionStatus = PaymentTransactionStatus.PENDING,
    var time: LocalDateTime = LocalDateTime.now(),
    var totalAmount: BigDecimal? = null,
    var data: JsonNode? = null,
)
