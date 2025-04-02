package vn.vietlife.adminservice.exception

abstract class AppException(val code: String, message: String, val data: Any? = null) : RuntimeException(message)

interface ValidateException

interface NotFoundException

interface PermissionNotAllowedException
