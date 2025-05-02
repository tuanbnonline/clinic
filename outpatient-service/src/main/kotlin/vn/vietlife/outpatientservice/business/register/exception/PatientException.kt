package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException


open class PatientException(code: String, message: String, data: Any?) : AppException(code, message, data) {
}

class PatientNotFoundException(code: String, message: String, data: Any? = null) :
    vn.vietlife.outpatientservice.business.register.exception.PatientException(code, message, data)