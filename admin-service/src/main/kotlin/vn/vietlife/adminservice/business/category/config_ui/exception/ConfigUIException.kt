package vn.vietlife.adminservice.business.category.config_ui.exception

import vn.vietlife.adminservice.exception.AppException
import vn.vietlife.adminservice.exception.NotFoundException

open class ConfigUIException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class ConfigUINotFoundException(code: String, message: String, data: Any? = null) :
    ConfigUIException(code, message, data),
    NotFoundException