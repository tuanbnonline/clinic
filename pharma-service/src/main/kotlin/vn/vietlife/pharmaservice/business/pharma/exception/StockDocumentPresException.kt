package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StockDocumentPresException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StockDocumentPresNotFoundException(code: String, message: String) :
    StockDocumentPresException(code, message, null) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}