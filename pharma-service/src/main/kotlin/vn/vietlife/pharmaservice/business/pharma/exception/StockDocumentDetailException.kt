package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class StockDocumentDetailException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StockDocumentDetailNotFoundException(code: String, message: String, data: Any? = null) :
    StockDocumentDetailException(code, message, data), NotFoundException