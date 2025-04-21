package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class MedicineException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class MedicineNotFoundException(code: String, message: String, data: Any? = null) :
    MedicineException(code, message, data), NotFoundException