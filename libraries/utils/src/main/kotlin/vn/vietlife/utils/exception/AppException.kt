package vn.vietlife.utils.exception

interface ServiceException {
    fun getResponseCode(): ResponseCode {
        return ResponseCode.UNDEFINED
    }
}

abstract class AppException(val code: String, message: String, val data: Any? = null, val clazz: Class<*>? = null) :
    RuntimeException(message), ServiceException

class FeignException(code: String, message: String, data: Any? = null, clazz: Class<*>? = null) :
    AppException(code, message, data, clazz), ServiceException

