package vn.vietlife.customerservice.business.appointment.dto.request

import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.time.LocalDateTime

data class SearchAppointmentRequestDTO(
    val resourceId: Long? = null,
    val empService: Long? = null,
    val status: AppointmentStatus? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val timeAppointmentFrom: LocalDateTime? = null,
    val timeAppointmentTo: LocalDateTime? = null,
)
