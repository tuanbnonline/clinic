package vn.vietlife.authservice.exception

import vn.vietlife.authservice.entity.User
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class UserException(code: String, message: String, data: Any?, clazz: Class<*> = User::class.java) :
    AppException(code, message, data, clazz)

class UserValidateException(code: String, message: String, data: Any? = null) :
    UserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_PRECONDITION_FAILED
}

class UserNotFoundException(code: String, message: String, data: Any? = null) :
    UserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_NOT_FOUND
}

class UserDuplicateCodeException(code: String, message: String, data: Any? = null) :
    UserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_PRECONDITION_FAILED
}

class UserPermissionException(code: String, message: String, data: Any? = null) :
    UserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_FORBIDDEN
}