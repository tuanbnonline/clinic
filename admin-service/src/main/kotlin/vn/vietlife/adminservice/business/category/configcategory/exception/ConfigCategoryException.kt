package vn.vietlife.adminservice.business.category.configcategory.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class ConfigCategoryException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class ConfigCategoryNotFoundException(code: String, message: String, data: Any? = null) :
    ConfigCategoryException(code, message, data),
    NotFoundException