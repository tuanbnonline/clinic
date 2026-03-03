package vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction

import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import java.math.BigDecimal
import java.util.*

data class PaymentTransactionMethodRequest(
    val paymentTransactionId: UUID,
    val amount: BigDecimal,
    val methodType: PaymentTransactionMethodType,
) {
}