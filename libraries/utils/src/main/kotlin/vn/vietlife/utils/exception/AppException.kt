package vn.vietlife.utils.exception

interface ServiceException {
    fun getResponseCode(): ResponseCode {
        return ResponseCode.UNDEFINED
    }
}

abstract class AppException(val code: String, message: String, val data: Any? = null, val clazz: Class<*>? = null) :
    RuntimeException(message), ServiceException


