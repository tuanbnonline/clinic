package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class VoucherSerialException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, VoucherSerial::class.java)

class VoucherSerialNotFoundException(code: String, message: String, data: Any? = null) :
    VoucherSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class VoucherSerialDuplicatedException(code: String, message: String, data: Any? = null) :
    VoucherSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class VoucherSerialNotNewException(code: String, message: String, data: Any? = null) :
    VoucherSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
}

class VoucherSerialNotValidException(code: String, message: String, data: Any? = null) :
    VoucherSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class VoucherSerialCannotIssueException(code: String, message: String, data: Any? = null) :
    VoucherSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
}