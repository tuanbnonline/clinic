package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class EmployeeException(code: String, message: String, data: Any?, clazz: Class<*> = Employee::class.java) :
    AppException(code, message, data, clazz)

class EmployeeValidateException(code: String, message: String, data: Any? = null) :
    EmployeeException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

class EmployeeNotFoundException(code: String, message: String, data: Any? = null) :
    EmployeeException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class EmployeeDuplicateCodeException(code: String, message: String, data: Any? = null) :
    EmployeeException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}


class EmployeePermissionException(code: String, message: String, data: Any? = null) :
    EmployeeException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_FORBIDDEN
}