package vn.vietlife.customerservice.business.appointment.dto.request

import java.time.LocalDateTime
import java.util.UUID

data class CountAppointmentDTO(
    var appointmentId: UUID? = null,
    var serviceId: UUID? = null,
    var empService: UUID? = null,
    var timeAppointment: LocalDateTime? = null,
)
