package vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction

import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import java.time.LocalDateTime

data class PaymentTransactionSearchModel(
    var patientName: String? = null,
    var registerCode: String? = null,
    var fromDateTime: LocalDateTime? = null,
    var toDateTime: LocalDateTime? = null,
    var type: PaymentTransactionType? = null,
    var status: PaymentTransactionStatus? = null,
)