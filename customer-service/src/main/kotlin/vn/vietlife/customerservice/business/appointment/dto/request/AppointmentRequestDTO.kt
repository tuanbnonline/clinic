package vn.vietlife.customerservice.business.appointment.dto.request

import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.time.LocalDate
import java.time.LocalDateTime

data class AppointmentRequestDTO(
    var empReceivedId: Long? = null,
    var resourceId: Long? = null,
    var referrer: String? = null,
    var phoneBooking: String? = null,
    var timeBooking: LocalDateTime? = null,
    var customerId: Long? = null,
    var customerName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var age: Int? = null,
    var monthOld: Int? = null,
    var genderId: Long? = null,
    var customerPhone: String? = null,
    var customerEmail: String? = null,
    var customerSocial: String? = null,
    var customerAdd: String? = null,
    var customerAddId: Long? = null,
    var customerFullAdd: String? = null,
    var registerType: String? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    var status: AppointmentStatus? = null,
    var timeAccept: LocalDateTime? = null,

    var services: List<AppointmentRequestDetailDTO>? = null
)
