package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class EmployeePartnerOrgException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = EmployeePartnerOrg::class.java
) :
    AppException(code, message, data, clazz)

class EmployeePartnerOrgNotFoundException(code: String, message: String, data: Any? = null) :
    EmployeePartnerOrgException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class EmployeePartnerOrgValidateException(code: String, message: String, data: Any? = null) :
    EmployeePartnerOrgException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}