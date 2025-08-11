package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.utils.exception.AppException


open class RegisterServiceException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = RegisterServiceEntity::class.java
) : AppException(code, message, data, clazz) {
}

class RegisterServiceNotFoundException(code: String, message: String, data: Any? = null) :
    RegisterServiceException(code, message, data)

class RegisterServiceOperationException(code: String, message: String, data: Any? = null) :
    RegisterServiceException(code, message, data)