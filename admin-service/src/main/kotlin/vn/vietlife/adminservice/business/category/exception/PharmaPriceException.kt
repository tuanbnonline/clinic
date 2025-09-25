package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaPriceException(code: String, message: String, data: Any? = null) : AppException(code, message, data) {
}

class PharmaPriceNotFoundException(code: String, message: String, data: Any? = null) :
    PharmaPriceException(code, message, null) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class PharmaPriceInvalidException(code: String, message: String, data: Any? = null) :
    PharmaPriceException(code, message, null) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}