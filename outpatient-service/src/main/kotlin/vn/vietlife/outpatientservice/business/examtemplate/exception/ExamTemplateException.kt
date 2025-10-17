package vn.vietlife.outpatientservice.business.examtemplate.exception

import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamTemplate
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode


open class ExamTemplateException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = ExamTemplate::class.java,
) : AppException(code, message, data, clazz)

class ExamTemplateNotFoundException(code: String, message: String, data: Any? = null) :
    ExamTemplateException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_NOT_FOUND

}

class ExamIcdTemplateNotValidException(code: String, message: String, data: Any? = null) :
    ExamTemplateException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.OUTPATIENT_PRECONDITION_FAILED

}