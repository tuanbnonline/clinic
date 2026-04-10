package vn.vietlife.customerservice.mobile.business.appointment.mapper

import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.core.constant.customer.AppointmentStatus
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.CreateAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.exception.InvalidAppointmentDateException
import vn.vietlife.customerservice.mobile.business.appointment.exception.InvalidAppointmentTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object AppointmentMapper {

    fun toEntity(req: CreateAppointmentRequest): Appointment {
        return Appointment(
            customerName = req.customerName,
            phoneBooking = req.phoneBooking,
            siteId = req.siteId,
            timeAppointment = combineDateTime(req.appointmentDate, req.appointmentTime),
            note = req.note,
            timeBooking = LocalDateTime.now(),
            status = AppointmentStatus.CREATING
        )
    }

    private fun combineDateTime(date: LocalDate?, time: String?): LocalDateTime? {

        if (date == null) return null

        if (date.isBefore(LocalDate.now())) {
            throw InvalidAppointmentDateException(
                message = "Ngày đặt lịch không được ở quá khứ",
                data = date
            )
        }

        val formatter = DateTimeFormatter.ofPattern("HH:mm")

        val localTime = if (time.isNullOrBlank()) {
            LocalTime.MIDNIGHT
        } else {
            try {
                LocalTime.parse(time, formatter)
            } catch (ex: Exception) {
                throw InvalidAppointmentTimeException(
                    message = "Sai định dạng giờ: $time, mong muốn HH:mm",
                    data = time
                )
            }
        }

        val dateTime = LocalDateTime.of(date, localTime)

        if (dateTime.isBefore(LocalDateTime.now())) {
            throw InvalidAppointmentDateException(
                message = "Thời gian đặt lịch phải lớn hơn hiện tại",
                data = dateTime
            )
        }

        return dateTime
    }
}