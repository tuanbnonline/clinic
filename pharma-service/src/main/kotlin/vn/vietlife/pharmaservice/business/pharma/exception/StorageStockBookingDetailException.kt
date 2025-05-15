package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class StorageStockBookingDetailException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StorageStockBookingDetailNotFoundException(
    code: String,
    message: String,
    data: Any? = null
) : StorageStockBookingDetailException(code, message, data), NotFoundException