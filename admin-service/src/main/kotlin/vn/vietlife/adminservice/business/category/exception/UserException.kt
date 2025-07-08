package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class UserException(code: String, message: String, data: Any?, clazz: Class<*> = User::class.java) :
    AppException(code, message, data, clazz)

class UserValidateException(code: String, message: String, data: Any? = null) :
    UserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}

class UserNotFoundException(code: String, message: String, data: Any? = null) :
    UserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}
