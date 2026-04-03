package vn.vietlife.customerservice.mobile.business.appointment.dto.response

import java.time.LocalDateTime
import java.util.UUID

interface SearchAppointmentProjection {
    fun getId(): UUID?
    fun getCustomerName(): String?
    fun getPhoneBooking(): String?
    fun getTimeAppointment(): LocalDateTime?
    fun getServiceCombo(): String?
    fun getServiceDoctor(): String?
    fun getReasonForVisit(): String?
    fun getNote(): String?
}