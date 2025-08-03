package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.PharmaPriceRate
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaPriceRateException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*> = PharmaPriceRate::class.java,
) :
    AppException(code, message, data, clazz)

class PharmaPriceRateExceptionNotFoundException(code: String, message: String, data: Any? = null) :
    PharmaPriceRateException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}
