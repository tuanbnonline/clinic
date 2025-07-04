package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StorageUserException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = StorageUser::class.java
) :
    AppException(code, message, data, clazz)

class StorageUserNotFoundException(code: String, message: String, data: Any? = null) :
    StorageUserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class StorageUserManagerRoleException(code: String, message: String, data: Any? = null) :
    StorageUserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

class StorageUserExistsRoleException(code: String, message: String, data: Any? = null) :
    StorageUserException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}