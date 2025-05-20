package vn.vietlife.customerservice.business.service_customer_combo.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class ServiceCustomerComboException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data) {
}

class ServiceCustomerComboNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceCustomerComboException(code, message, data), NotFoundException
