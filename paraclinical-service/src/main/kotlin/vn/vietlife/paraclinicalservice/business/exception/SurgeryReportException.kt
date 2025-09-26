package vn.vietlife.paraclinicalservice.business.exception

import vn.vietlife.utils.exception.AppException


open class SurgeryReportException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data) {
}

class SurgeryReportNotFoundException(code: String, message: String, data: Any? = null) :
    SurgeryReportException(code, message, data)