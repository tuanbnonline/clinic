package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class ServicePriceException(code: String, message: String, data: Any? = null) : AppException(code, message, data) {
}

class ServiceNotFoundException(code: String, message: String, data: Any? = null) :
    ServicePriceException(code, message, null), NotFoundException