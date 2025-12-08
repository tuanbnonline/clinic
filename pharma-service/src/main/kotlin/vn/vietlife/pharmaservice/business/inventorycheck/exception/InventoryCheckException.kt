package vn.vietlife.pharmaservice.business.inventorycheck.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class InventoryCheckException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

open class InventoryCheckNotFoundException(code: String, message: String, data: Any? = null) :
    InventoryCheckException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}


