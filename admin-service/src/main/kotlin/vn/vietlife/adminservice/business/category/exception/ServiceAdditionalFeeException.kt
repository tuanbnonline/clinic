package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException

open class ServiceAdditionalFeeException(code: String, message: String, data: Any?) : AppException(code, message, data)

class ServiceAdditionalFeeNotFoundException(
    code: String = "SERVICE_ADDITIONAL_FEE_STEP_NOT_FOUND",
    message: String,
    data: Any? = null
) : ServiceAdditionalFeeException(code, message, data)

class ServiceAdditionalFeeEmptyException(
    code: String = "SERVICE_ADDITIONAL_FEE_STEP_EMPTY",
    message: String,
    data: Any? = null
) : ServiceAdditionalFeeException(code, message, data)

class ServiceAdditionalFeeStepInvalidException(
    code: String = "SERVICE_ADDITIONAL_FEE_STEP_INVALID",
    message: String,
    data: Any? = null
) : ServiceAdditionalFeeException(code, message, data)

class ServiceAdditionalFeeInvalidException(
    code: String = "SERVICE_ADDITIONAL_FEE_INVALID",
    message: String,
    data: Any? = null
) : ServiceAdditionalFeeException(code, message, data)
