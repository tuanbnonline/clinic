package vn.vietlife.utils.exception

abstract class AppException(val code: String, message: String, val data: Any? = null, clazz: Class<*>? = null) :
    RuntimeException(message)

interface ValidateException

interface NotFoundException

interface PermissionNotAllowedException
