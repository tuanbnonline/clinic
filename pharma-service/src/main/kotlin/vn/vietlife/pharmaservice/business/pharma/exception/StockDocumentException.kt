package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class StockDocumentException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class StockDocumentNotFoundException(code: String, message: String, data: Any? = null) :
    StockDocumentException(code, message, data), NotFoundException