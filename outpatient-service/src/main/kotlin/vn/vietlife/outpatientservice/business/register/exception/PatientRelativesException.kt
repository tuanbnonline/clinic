package vn.vietlife.outpatientservice.business.register.exception

import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import vn.vietlife.utils.exception.AppException


open class PatientRelativesException(
    code: String,
    message: String,
    data: Any?,
    clazz: Class<*> = PatientRelativesEntity::class.java,
) : AppException(code, message, data, clazz) {
}

class PatientRelativesNotFoundException(code: String, message: String, data: Any? = null) :
    PatientRelativesException(code, message, data)

class PatientRelativesConflictException(code: String, message: String, data: Any? = null) :
    PatientRelativesException(code, message, data)
class PatientRelativesNotValidException(code: String, message: String, data: Any? = null) :
    PatientRelativesException(code, message, data)