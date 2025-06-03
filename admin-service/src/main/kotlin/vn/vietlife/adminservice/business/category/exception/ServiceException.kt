package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ServiceException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = Service::class.java) {
}

class ServiceValidationException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}

