package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException


open class PatientInsuranceException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class PatientInsuranceNotFoundException(code: String, message: String, data: Any? = null) :
    PatientInsuranceException(code, message, data)