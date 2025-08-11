package vn.vietlife.outpatientservice.business.examination.exception

import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingEntity
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ExamNursingException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = ExamNursingEntity::class.java) {
}

class ExamNursingNotFoundException(code: String, message: String, data: Any? = null) :
    ExamException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_NOT_FOUND
}
