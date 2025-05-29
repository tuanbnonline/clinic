package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StockDocumentDetailException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StockDocumentDetailNotFoundException(code: String, message: String, data: Any? = null) :
    StockDocumentDetailException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}