package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.PermissionNotAllowedException
import vn.vietlife.utils.exception.ValidateException

open class CategoryException(code: String, message: String, data: Any?) :
    AppException(code, message, data, clazz = Category::class.java)

class CategoryValidateException(code: String, message: String, data: Any? = null) :
    CategoryException(code, message, data),
    ValidateException

class CategoryNotFoundException(code: String, message: String, data: Any? = null) :
    CategoryException(code, message, data),
    NotFoundException

class CategoryPermissionException(code: String, message: String, data: Any? = null) :
    CategoryException(code, message, data),
    PermissionNotAllowedException