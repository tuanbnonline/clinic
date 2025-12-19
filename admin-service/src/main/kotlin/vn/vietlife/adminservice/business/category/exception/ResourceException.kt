package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ResourceException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = Resource::class.java)

class ResourceNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class ResourceInUseException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

class ResourceDuplicateException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}

class ResourceValidateException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}
