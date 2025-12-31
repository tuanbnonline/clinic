package vn.vietlife.reportservice.exception

import vn.vietlife.utils.exception.AppException

open class ReportException(code: String, message: String, data: Any?) : AppException(code, message, data)

class ReportExceptionNoDataException(code: String, message: String, data: Any? = null) :
    ReportException(code, message, data)