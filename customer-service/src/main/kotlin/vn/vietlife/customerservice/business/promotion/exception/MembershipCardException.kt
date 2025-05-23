package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class MembershipCardException(code: String, message: String, data: Any? = null) : AppException(code, message, data)
class MembershipCardNotFoundException(code: String, message: String, data: Any? = null) :
    MembershipCardException(code, message, data), NotFoundException