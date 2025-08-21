package vn.vietlife.customerservice.business.appointment.dto.request

import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.time.LocalDate
import java.util.*

data class SearchAppointmentRequestDTO(
    val resourceId: UUID? = null,
    val empService: UUID? = null,
    val empReceivedId: UUID? = null,
    val status: AppointmentStatus? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val timeAppointmentFrom: LocalDate? = null,
    val timeAppointmentTo: LocalDate? = null,
)
