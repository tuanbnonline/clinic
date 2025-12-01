package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class MembershipCardMemberException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class MembershipCardMemberNotFoundException(code: String, message: String, data: Any? = null) :
    MembershipCardMemberException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class MembershipCardMemberCannotIssueException(code: String, message: String, data: Any? = null) :
    MembershipCardMemberException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}

class MembershipMemberNotValidException(code: String, message: String, data: Any? = null) :
    MembershipCardMemberException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}