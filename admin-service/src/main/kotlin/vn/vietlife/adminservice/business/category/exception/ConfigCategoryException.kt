package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ConfigCategoryException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class ConfigCategoryNotFoundException(code: String, message: String, data: Any? = null) :
    ConfigCategoryException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}