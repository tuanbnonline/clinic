package vn.vietlife.outpatientservice.business.medicaldocument.exception

import vn.vietlife.utils.exception.AppException

open class MedicalDocumentException(code: String, message: String, data: Any?) : AppException(code, message, data)

class MedicalDocumentNotFoundException(code: String, message: String, data: Any? = null) :
    MedicalDocumentException(code, message, data)