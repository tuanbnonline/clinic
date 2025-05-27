package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ServicePriceException(code: String, message: String, data: Any? = null) : AppException(code, message, data) {
}

class ServicePriceNotFoundException(code: String, message: String, data: Any? = null) :
    ServicePriceException(code, message, null) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class ServicePriceInvalidException(code: String, message: String, data: Any? = null) :
    ServicePriceException(code, message, null) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}