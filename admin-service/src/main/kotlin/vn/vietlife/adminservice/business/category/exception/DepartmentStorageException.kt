package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.StorageNorm
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class DepartmentStorageException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = StorageNorm::class.java
) :
    AppException(code, message, data, clazz)

class DepartmentStorageNotFoundException(code: String, message: String, data: Any? = null) :
    DepartmentStorageException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}