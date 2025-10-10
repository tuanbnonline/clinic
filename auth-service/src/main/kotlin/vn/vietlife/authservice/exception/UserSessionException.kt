package vn.vietlife.authservice.exception

import vn.vietlife.authservice.entity.UserSession
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class UserSessionException(code: String, message: String, data: Any?, clazz: Class<*> = UserSession::class.java) :
    AppException(code, message, data, clazz)

class UserSessionValidateException(code: String, message: String, data: Any? = null) :
    UserSessionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_PRECONDITION_FAILED
}

class UserSessionNotFoundException(code: String, message: String, data: Any? = null) :
    UserSessionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_NOT_FOUND
}

class UserSessionDuplicateCodeException(code: String, message: String, data: Any? = null) :
    UserSessionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_PRECONDITION_FAILED
}

class UserSessionPermissionException(code: String, message: String, data: Any? = null) :
    UserSessionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_FORBIDDEN
}