package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import vn.vietlife.utils.exception.AppException


open class VitalSignException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = VitalSignEntity::class.java
) : AppException(code, message, data, clazz) {
}

class VitalSignNotFoundException(code: String, message: String, data: Any? = null) :
    VitalSignException(code, message, data)