package vn.vietlife.adminservice.business.category.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class MedicineException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class MedicineNotFoundException(code: String, message: String, data: Any? = null) :
    MedicineException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.ADMIN_NOT_FOUND
}

class MedicineDuplicateException(
    code: String,
    message: String,
    data: Any? = null
) : MedicineException(code, message, data) {

    override fun getResponseCode(): ResponseCode =
        ResponseCode.ADMIN_INTERNAL_SERVER_ERROR
}