package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class BusinessPartnerException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = Action::class.java)

class BusinessPartnerNotFoundException(code: String, message: String, data: Any? = null) :
    BusinessPartnerException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}
