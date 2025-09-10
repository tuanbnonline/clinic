package vn.vietlife.customerservice.business.serviceCustomerCombo.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ServiceCustomerComboException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data) {
}

class ServiceCustomerComboNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceCustomerComboException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class ServiceCustomerComboInUsedException(code: String, message: String, data: Any? = null) :
    ServiceCustomerComboException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}
