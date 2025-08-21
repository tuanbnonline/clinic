package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException


open class ServiceResultHeaderException(code: String, message: String, data: Any?) : AppException(code, message, data) {
}

class ServiceResultHeaderNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceResultHeaderException(code, message, data)