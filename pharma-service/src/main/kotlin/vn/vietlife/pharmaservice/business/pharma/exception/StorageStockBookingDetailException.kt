package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StorageStockBookingDetailException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StorageStockBookingDetailNotFoundException(
    code: String,
    message: String,
    data: Any? = null
) : StorageStockBookingDetailException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}

class StorageStockBookingDetailNotEnoughException(
    code: String,
    message: String,
    data: Any? = null
) : StorageStockBookingDetailException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}