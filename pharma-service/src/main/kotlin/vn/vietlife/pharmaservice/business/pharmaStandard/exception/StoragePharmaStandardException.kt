package vn.vietlife.pharmaservice.business.pharmaStandard.exception

import vn.vietlife.pharmaservice.business.pharmaStandard.entity.StoragePharmaStandard
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StoragePharmaStandardException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = StoragePharmaStandard::class.java,
) :
    AppException(code, message, data, clazz)

class StoragePharmaStandardNotFoundException(code: String, message: String, data: Any? = null) :
    StoragePharmaStandardException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_PRECONDITION_FAILED
}