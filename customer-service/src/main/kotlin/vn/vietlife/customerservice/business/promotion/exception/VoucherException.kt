package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class VoucherException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, Voucher::class.java)

class VoucherNotFoundException(code: String, message: String, data: Any? = null) :
    VoucherException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class VoucherDuplicatedException(code: String, message: String, data: Any? = null) :
    VoucherException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class VoucherNotNewException(code: String, message: String, data: Any? = null) : VoucherException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
}

class VoucherNotValidException(code: String, message: String, data: Any? = null) :
    VoucherException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class VoucherCannotIssueException(code: String, message: String, data: Any? = null) :
    VoucherException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
}