package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class MembershipCardException(code: String, message: String, data: Any? = null) : AppException(code, message, data)
class MembershipCardNotFoundException(code: String, message: String, data: Any? = null) :
    MembershipCardException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class MembershipCardCannotIssueException(code: String, message: String, data: Any? = null) :
    MembershipCardException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class MembershipNotValidException(code: String, message: String, data: Any? = null) :
    MembershipCardException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}