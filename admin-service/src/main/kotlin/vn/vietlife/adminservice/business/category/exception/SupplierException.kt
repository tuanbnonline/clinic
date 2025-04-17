package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class SupplierException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class SupplierNotFoundException(code: String, message: String) : SupplierException(code, message), NotFoundException