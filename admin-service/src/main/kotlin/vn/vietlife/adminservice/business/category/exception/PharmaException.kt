package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = Pharma::class.java) {
}

class PharmaValidationException(code: String, message: String, data: Any? = null) :
    PharmaException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_PRECONDITION_FAILED
}
