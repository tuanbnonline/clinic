package vn.vietlife.outpatientservice.business.examination.exception

import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ExamException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = ExamEntity::class.java)

class ExamValidationException(code: String, message: String, data: Any? = null) :
    ExamException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_BAD_REQUEST
}

class ExamNotFoundException(code: String, message: String, data: Any? = null) :
    ExamException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_NOT_FOUND
}

class ExamPreconditionFailedException(code: String, message: String, data: Any? = null) :
    ExamException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_PRECONDITION_FAILED
}
