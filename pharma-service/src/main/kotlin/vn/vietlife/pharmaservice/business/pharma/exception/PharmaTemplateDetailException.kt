package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaTemplateDetailException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<PharmaTemplateDetail> = PharmaTemplateDetail::class.java
) :
    AppException(code, message, data, clazz)

class PharmaTemplateDetailNotFoundException(code: String, message: String) :
    PharmaTemplateException(code, message) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}