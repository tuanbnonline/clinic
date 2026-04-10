package vn.vietlife.customerservice.mobile.business.appointment.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class AppointmentException(code: String, message: String, data: Any? = null) : AppException(code, message, data)

class AppointmentNotFoundException(code: String, message: String, data: Any? = null) :
    AppointmentException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

class InvalidAppointmentTimeException(
    message: String = "Sai giờ đặt lịch",
    data: Any? = null
) : AppointmentException(
    code = "INVALID_APPOINTMENT_TIME",
    message = message,
    data = data
) {
    override fun getResponseCode(): ResponseCode =
        ResponseCode.UNDEFINED
}

class InvalidAppointmentDateException(
    message: String = "Sai ngày đặt lịch",
    data: Any? = null
) : AppointmentException(
    code = "INVALID_APPOINTMENT_DATE",
    message = message,
    data = data
) {
    override fun getResponseCode(): ResponseCode =
        ResponseCode.UNDEFINED
}