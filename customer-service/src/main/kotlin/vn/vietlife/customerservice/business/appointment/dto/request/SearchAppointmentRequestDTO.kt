package vn.vietlife.customerservice.business.appointment.dto.request

import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.time.LocalDate

data class SearchAppointmentRequestDTO(
    val resourceId: Long? = null,
    val empService: Long? = null,
    val empReceivedId: Long? = null,
    val status: AppointmentStatus? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val timeAppointmentFrom: LocalDate? = null,
    val timeAppointmentTo: LocalDate? = null,
)
