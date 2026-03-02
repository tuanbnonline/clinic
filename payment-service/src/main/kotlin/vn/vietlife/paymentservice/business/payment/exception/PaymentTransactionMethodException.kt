package vn.vietlife.paymentservice.business.payment.exception

import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PaymentTransactionMethodException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, PaymentTransaction::class.java)

class PaymentTransactionMethodNotFoundException(code: String, message: String, data: Any? = null) :
    PaymentTransactionMethodException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PAYMENT_NOT_FOUND
}

class PaymentTransactionMethodInvalidException(code: String, message: String, data: Any? = null) :
    PaymentTransactionMethodException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PAYMENT_NOT_FOUND
}
