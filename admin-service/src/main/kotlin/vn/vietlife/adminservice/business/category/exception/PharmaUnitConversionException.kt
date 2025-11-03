package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaUnitConversionException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = Category::class.java,
) :
    AppException(code, message, data, clazz)

class PharmaUnitConversionValidateException(code: String, message: String, data: Any? = null) :
    PharmaUnitConversionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

class PharmaUnitConversionNotFoundException(code: String, message: String, data: Any? = null) :
    PharmaUnitConversionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}
