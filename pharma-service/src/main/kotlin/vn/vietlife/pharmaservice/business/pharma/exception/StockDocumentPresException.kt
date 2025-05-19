package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class StockDocumentPresException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StockDocumentPresNotFoundException(code: String, message: String) :
    StockDocumentPresException(code, message, null), NotFoundException