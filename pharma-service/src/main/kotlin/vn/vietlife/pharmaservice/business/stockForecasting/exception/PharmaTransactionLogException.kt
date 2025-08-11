package vn.vietlife.pharmaservice.business.stockForecasting.exception

import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PharmaTransactionLogException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = PharmaTransactionLog::class.java,
) :
    AppException(code, message, data, clazz)

class PharmaTransactionLogInvalidException(code: String, message: String, data: Any? = null) :
    PharmaTransactionLogException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_PRECONDITION_FAILED
}