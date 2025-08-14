package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PromotionProgramException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class PromotionProgramNotFoundException(code: String, message: String, data: Any? = null) :
    PromotionProgramException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class PromotionProgramDuplicateCodeException(code: String, message: String, data: Any? = null) :
    PromotionProgramException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
}