package vn.vietlife.paraclinicalservice.business.exception

import vn.vietlife.utils.exception.AppException


open class ServiceResultHeaderException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data) {
}

class ServiceResultHeaderNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceResultHeaderException(code, message, data)