package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class AdministrativeDivisionException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class AdministrativeDivisionNotFoundException(code: String, message: String, data: Any? = null) :
    AdministrativeDivisionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}