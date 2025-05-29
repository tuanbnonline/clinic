package vn.vietlife.customerservice.business.appointment.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class AppointmentException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class AppointmentNotFoundException(code: String, message: String, data: Any? = null) :
    AppointmentException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}