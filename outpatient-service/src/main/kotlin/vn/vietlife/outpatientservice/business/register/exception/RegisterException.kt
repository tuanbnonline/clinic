package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException

open class RegisterException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class RegisterNotFoundException(code: String, message: String, data: Any? = null) :
    RegisterException(code, message, data)