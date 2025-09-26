package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Survey
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class SurveyException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = Survey::class.java) {
}

class SurveyNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class SurveyInUseException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

