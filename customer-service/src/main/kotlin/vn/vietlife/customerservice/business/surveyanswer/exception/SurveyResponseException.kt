package vn.vietlife.customerservice.business.surveyanswer.exception

import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyResponse
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class SurveyResponseException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = SurveyResponse::class.java)

class SurveyResponseNotFoundException(code: String, message: String, data: Any? = null) :
    SurveyResponseException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class SurveyResponseBadRequestException(code: String, message: String, data: Any? = null) :
    SurveyResponseException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}

