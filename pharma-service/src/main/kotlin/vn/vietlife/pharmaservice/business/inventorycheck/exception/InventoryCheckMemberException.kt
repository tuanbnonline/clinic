package vn.vietlife.pharmaservice.business.inventorycheck.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class InventoryCheckMemberException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

open class InventoryCheckMemberNotFoundException(code: String, message: String, data: Any? = null) :
    InventoryCheckMemberException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}


