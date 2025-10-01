package vn.vietlife.authservice.exception

import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class UserCredentialException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = UserCredential::class.java
) :
    AppException(code, message, data, clazz)

class UserCredentialValidateException(code: String, message: String, data: Any? = null) :
    UserCredentialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_PRECONDITION_FAILED
}

class UserCredentialNotFoundException(code: String, message: String, data: Any? = null) :
    UserCredentialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_NOT_FOUND
}

class UserCredentialDuplicateCodeException(code: String, message: String, data: Any? = null) :
    UserCredentialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_PRECONDITION_FAILED
}

class UserCredentialPermissionException(code: String, message: String, data: Any? = null) :
    UserCredentialException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.AUTH_FORBIDDEN
}