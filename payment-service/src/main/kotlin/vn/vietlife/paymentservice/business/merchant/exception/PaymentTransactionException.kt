package vn.vietlife.paymentservice.business.merchant.exception

import vn.vietlife.paymentservice.business.merchant.entity.PaymentTransaction
import vn.vietlife.utils.exception.AppException

open class PaymentTransactionException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = PaymentTransaction::class.java)

open class PaymentTransactionNotFoundException(code: String, message: String, data: Any? = null) :
    PaymentTransactionException(code, message, data)
