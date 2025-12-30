package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class ActionException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, clazz = Action::class.java)

class ActionNotFoundException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class ActionInUseException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_PRECONDITION_FAILED
}

class ActionDuplicateException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}

class ActionValidateException(code: String, message: String, data: Any? = null) :
    ServiceException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_BAD_REQUEST
}
