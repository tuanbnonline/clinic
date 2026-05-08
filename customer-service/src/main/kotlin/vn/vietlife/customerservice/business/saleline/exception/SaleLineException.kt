package vn.vietlife.customerservice.business.saleline.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class SaleLineException(code: String, message: String, data: Any? = null) : AppException(code, message, data)
class SaleLineNotFoundException(code: String, message: String, data: Any? = null) :
    SaleLineException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class SaleLineCannotIssueException(code: String, message: String, data: Any? = null) :
    SaleLineException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class SaleLineNotValidException(code: String, message: String, data: Any? = null) :
    SaleLineException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}