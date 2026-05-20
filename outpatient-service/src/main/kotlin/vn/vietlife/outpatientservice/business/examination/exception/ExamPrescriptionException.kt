package vn.vietlife.outpatientservice.business.examination.exception

import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ExamPrescriptionException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = ExamPrescriptionEntity::class.java)

class ExamPrescriptionNotFoundException(code: String, message: String, data: Any? = null) :
    ExamPrescriptionException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_NOT_FOUND
}
