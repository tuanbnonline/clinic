package vn.vietlife.customerservice.business.appointment.dto.request

import java.util.*

data class AppointmentRequestDetailDTO(
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var empService: UUID? = null,
)
