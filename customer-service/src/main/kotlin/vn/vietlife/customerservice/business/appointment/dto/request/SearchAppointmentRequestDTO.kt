package vn.vietlife.customerservice.business.appointment.dto.request

import vn.vietlife.core.constant.customer.AppointmentStatus
import java.time.LocalDate
import java.util.*

data class SearchAppointmentRequestDTO(
    var resourceId: UUID? = null,
    var empService: UUID? = null,
    var empReceivedId: UUID? = null,
    var status: AppointmentStatus? = null,
    var customerName: String? = null,
    var customerPhone: String? = null,
    var timeAppointmentFrom: LocalDate? = null,
    var timeAppointmentTo: LocalDate? = null,
    var siteId: UUID? = null,
    var empDoctorId: UUID? = null,
)
