package vn.vietlife.pharmaservice.business.pharma.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StorageStockQuantityException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StorageStockQuantityNotFoundException(code: String, message: String) :
    StorageStockQuantityException(code, message) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}

class StorageStockQuantityNotEnoughException(code: String, message: String, data: Any? = null) :
    StorageStockQuantityException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_PRECONDITION_FAILED
}