package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class StorageStockQuantityException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StorageStockQuantityNotFoundException(code: String, message: String) :
    StorageStockQuantityException(code, message), NotFoundException