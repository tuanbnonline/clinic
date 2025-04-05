package vn.vietlife.adminservice.business.category.config_ui.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class ConfigUIException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class ConfigUINotFoundException(code: String, message: String, data: Any? = null) :
    ConfigUIException(code, message, data),
    NotFoundException