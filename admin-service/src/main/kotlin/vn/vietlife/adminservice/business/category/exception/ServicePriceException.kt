package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.ValidateException

open class ServicePriceException(code: String, message: String, data: Any? = null) : AppException(code, message, data) {
}

class ServicePriceNotFoundException(code: String, message: String, data: Any? = null) :
    ServicePriceException(code, message, null), NotFoundException

class ServicePriceInvalidException(code: String, message: String, data: Any? = null) :
    ServicePriceException(code, message, null), ValidateException