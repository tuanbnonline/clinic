package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import java.util.*

class PaymentTransactionResponse {
    var paymentTransactionId: UUID? = null
    var registerId: UUID? = null
    var patientId: UUID? = null
    var registerCode: String? = null
    var patientName: String? = null
    var paymentTransactionCode: String? = null
    var paymentTransactionTime: String? = null
    var status: String? = null
    var paymentTransactionMethods: List<PaymentTransactionMethod>? = listOf()
}

interface PaymentTransactionProjection {
    var paymentTransactionId: UUID?
    var registerId: UUID?
    var patientId: UUID?
    var registerCode: String?
    var patientName: String?
    var paymentTransactionCode: String?
    var paymentTransactionTime: String?
    var status: String?
}