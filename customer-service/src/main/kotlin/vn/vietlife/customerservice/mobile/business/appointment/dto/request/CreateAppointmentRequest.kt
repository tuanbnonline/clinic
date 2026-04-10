package vn.vietlife.customerservice.mobile.business.appointment.dto.request

import java.time.LocalDate
import java.util.UUID

data class CreateAppointmentRequest(
    var customerName: String? = null,
    var phoneBooking: String? = null,
    var siteId: UUID? = null,
    var appointmentDate: LocalDate? = null,
    var appointmentTime: String? = null,
    var serviceComboId: UUID? = null,
    var serviceDoctorId: UUID? = null,
    var reasonForVisit: String? = null,
    var note: String? = null,
)