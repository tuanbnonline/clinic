package vn.vietlife.paraclinicalservice.business.exception

import vn.vietlife.utils.exception.AppException


open class ClsMaterialUsedException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class ClsMaterialUsedNotFoundException(code: String, message: String, data: Any? = null) :
    ClsMaterialUsedException(code, message, data)