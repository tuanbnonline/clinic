package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class CategoryException(code: String, message: String, data: Any?, clazz: Class<*> = Category::class.java) :
    AppException(code, message, data, clazz)

class CategoryValidateException(code: String, message: String, data: Any? = null) :
    PharmaUnitConversionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

class CategoryNotFoundException(code: String, message: String, data: Any? = null) :
    PharmaUnitConversionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class CategoryDuplicateCodeException(code: String, message: String, data: Any? = null) :
    PharmaUnitConversionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}


class CategoryPermissionException(code: String, message: String, data: Any? = null) :
    PharmaUnitConversionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_FORBIDDEN
}