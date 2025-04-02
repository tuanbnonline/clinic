package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.exception.AppException
import vn.vietlife.adminservice.exception.NotFoundException
import vn.vietlife.adminservice.exception.PermissionNotAllowedException
import vn.vietlife.adminservice.exception.ValidateException

open class CategoryException(code: String, message: String, data: Any?) : AppException(code, message, data)

class CategoryValidateException(code: String, message: String, data: Any? = null) :
    CategoryException(code, message, data),
    ValidateException

class CategoryNotFoundException(code: String, message: String, data: Any? = null) :
    CategoryException(code, message, data),
    NotFoundException

class CategoryPermissionException(code: String, message: String, data: Any? = null) :
    CategoryException(code, message, data),
    PermissionNotAllowedException