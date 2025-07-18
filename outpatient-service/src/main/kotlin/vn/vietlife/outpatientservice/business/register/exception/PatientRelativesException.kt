package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException


open class PatientRelativesException(code: String, message: String, data: Any?) : AppException(code, message, data) {
}

class PatientRelativesNotFoundException(code: String, message: String, data: Any? = null) :
    PatientRelativesException(code, message, data)

class PatientRelativesConflictException(code: String, message: String, data: Any? = null) :
    PatientRelativesException(code, message, data)