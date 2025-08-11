package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException


open class SpecimenException(code: String, message: String, data: Any?) : AppException(code, message, data) {
}

class SpecimenNotFoundException(code: String, message: String, data: Any? = null) :
    SpecimenException(code, message, data)