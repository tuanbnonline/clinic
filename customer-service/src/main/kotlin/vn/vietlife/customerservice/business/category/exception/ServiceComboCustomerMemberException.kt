package vn.vietlife.customerservice.business.category.exception

import vn.vietlife.utils.exception.AppException


open class ServiceComboCustomerMemberException(code: String, message: String, data: Any?) : AppException(code, message, data)

class ServiceComboCustomerMemberExceptionNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceComboCustomerMemberException(code, message, data)