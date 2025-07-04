package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaTemplateException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<PharmaTemplate> = PharmaTemplate::class.java
) :
    AppException(code, message, data, clazz)

class PharmaTemplateNotFoundException(code: String, message: String) :
    PharmaTemplateException(code, message) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}