package vn.vietlife.customerservice.business.appointment.dto.request

import vn.vietlife.core.constant.customer.AppointmentStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class AppointmentRequestDTO(
    var empReceivedId: UUID? = null,
    var resourceId: UUID? = null,
    var referrer: String? = null,
    var phoneBooking: String? = null,
    var timeBooking: LocalDateTime? = null,
    var customerId: UUID? = null,
    var customerName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var age: Int? = null,
    var monthOld: Int? = null,
    var genderId: UUID? = null,
    var customerPhone: String? = null,
    var customerEmail: String? = null,
    var customerSocial: String? = null,
    var customerAdd: String? = null,
    var customerAddId: UUID? = null,
    var customerFullAdd: String? = null,
    var registerType: String? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    var status: AppointmentStatus? = null,
    var timeAccept: LocalDateTime? = null,

    var services: List<AppointmentRequestDetailDTO>? = null,
    var customerSocialChannelId: String? = null,
    var resourceBusinessPartnerId: UUID? = null,
    var registerPoliciesInfo: RegisterPoliciesRequestDTO = RegisterPoliciesRequestDTO(),
)