package vn.vietlife.customerservice.business.pricePolicy.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class PricePolicyException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class PricePolicyNotFoundException(code: String, message: String, data: Any? = null) :
    PricePolicyException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}