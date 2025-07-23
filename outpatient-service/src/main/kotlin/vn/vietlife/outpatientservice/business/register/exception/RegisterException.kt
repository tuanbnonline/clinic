package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.utils.exception.AppException

open class RegisterOrderException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class RegisterOrderNotFoundException(code: String, message: String, data: Any? = null) :
    RegisterOrderException(code, message, data)