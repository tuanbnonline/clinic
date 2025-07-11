package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class EmployeePartnerSaleException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = EmployeePartnerSale::class.java
) :
    AppException(code, message, data, clazz)

class EmployeePartnerSaleNotFoundException(code: String, message: String, data: Any? = null) :
    EmployeePartnerSaleException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class EmployeePartnerSaleValidateException(code: String, message: String, data: Any? = null) :
    EmployeePartnerSaleException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}