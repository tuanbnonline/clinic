package vn.vietlife.customerservice.business.appointment.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class AppointmentDetailException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class AppointmentDetailNotFoundException(code: String, message: String, data: Any? = null) :
    AppointmentDetailException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}