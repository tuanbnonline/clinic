package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StorageStockBookingException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StorageStockBookingNotFoundException(
    code: String,
    message: String,
    data: Any? = null,
) : StorageStockBookingException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}

class StorageStockBookingNotEnoughException(
    code: String,
    message: String,
    data: Any? = null,
) : StorageStockBookingException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}