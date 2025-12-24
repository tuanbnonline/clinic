package vn.vietlife.adminservice.business.auth.exception

import vn.vietlife.adminservice.business.auth.entity.ResourcePolicy
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ResourcePolicyException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = ResourcePolicy::class.java
) :
    AppException(code, message, data, clazz)

class ResourcePolicyNotFoundException(code: String, message: String, data: Any? = null) :
    ResourcePolicyException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class ResourcePolicyValidateException(code: String, message: String, data: Any? = null) :
    ResourcePolicyException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}

class ResourcePolicyDuplicateCodeException(code: String, message: String, data: Any? = null) :
    ResourcePolicyException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}