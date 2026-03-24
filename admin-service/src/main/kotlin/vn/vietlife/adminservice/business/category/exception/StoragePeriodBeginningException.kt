package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException


open class StoragePeriodBeginningException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class StoragePeriodBeginningNotFoundException(code: String, message: String, data: Any? = null) :
    StoragePeriodBeginningException(code, message, data)