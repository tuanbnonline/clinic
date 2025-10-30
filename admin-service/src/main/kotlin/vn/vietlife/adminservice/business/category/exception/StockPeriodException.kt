package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException


open class StockPeriodException(code: String, message: String, data: Any?) : AppException(code, message, data)

class StockPeriodNotFoundException(code: String, message: String, data: Any? = null) :
    StockPeriodException(code, message, data)