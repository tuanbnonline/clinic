package vn.vietlife.customerservice.mobile.business.appointment.dto.request

import java.time.LocalDate

data class SearchAppointmentRequest(
    var phone: String? = null,
    var appointmentFromDate: LocalDate? = null,
    var appointmentToDate: LocalDate? = null,
)