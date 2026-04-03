package vn.vietlife.customerservice.mobile.business.appointment.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class SearchAppointmentResponse(
    var id: UUID? = null,
    var customerName: String? = null,
    var phoneBooking: String? = null,
    var timeAppointment: LocalDateTime? = null,
    var serviceCombo: String? = null,
    var serviceDoctor: String? = null,
    var reasonForVisit: String? = null,
    var note: String? = null,
) {
    companion object {
        fun from(p: SearchAppointmentProjection): SearchAppointmentResponse {
            return SearchAppointmentResponse(
                id = p.getId(),
                customerName = p.getCustomerName(),
                phoneBooking = p.getPhoneBooking(),
                timeAppointment = p.getTimeAppointment(),
                serviceCombo = p.getServiceCombo(),
                serviceDoctor = p.getServiceDoctor(),
                reasonForVisit = p.getReasonForVisit(),
                note = p.getNote(),
            )
        }
    }
}
