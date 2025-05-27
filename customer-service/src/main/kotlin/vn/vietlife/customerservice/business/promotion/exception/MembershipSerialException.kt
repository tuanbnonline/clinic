package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class MembershipSerialException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, MembershipSerial::class.java)

class MembershipSerialNotFoundException(code: String, message: String, data: Any? = null) :
    MembershipSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class MembershipSerialDuplicatedException(code: String, message: String, data: Any? = null) :
    MembershipSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class MembershipSerialNotNewException(code: String, message: String, data: Any? = null) :
    MembershipSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
}

class MembershipSerialNotValidException(code: String, message: String, data: Any? = null) :
    MembershipSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class MembershipSerialCannotIssueException(code: String, message: String, data: Any? = null) :
    MembershipSerialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
}