package vn.vietlife.paraclinicalservice.business.exception

import vn.vietlife.utils.exception.AppException


open class ServiceResultProcedureException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data) {
}

class ServiceResultProcedureNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceResultProcedureException(code, message, data)