package vn.vietlife.customerservice.business.appointment.dto.response

import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjection
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.appointment.entity.Appointment}
 */
data class AppointmentDTO(
    var id: UUID? = null,
    var empReceivedId: UUID? = null,
    var empReceivedName: String? = null,
    var resourceId: UUID? = null,
    var resourceName: String? = null,
    var referrer: UUID? = null,
    var phoneBooking: String? = null,
    var timeBooking: LocalDateTime? = null,
    var customerId: UUID? = null,
    var customerName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var age: Int? = null,
    var genderId: UUID? = null,
    var genderName: String? = null,
    var customerPhone: String? = null,
    var customerEmail: String? = null,
    var customerSocial: String? = null,
    var customerAdd: String? = null,
    var customerAddId: UUID? = null,
    var customerFullAdd: String? = null,
    var registerType: UUID? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    var status: AppointmentStatus? = AppointmentStatus.CREATING,
    var timeAccept: LocalDateTime? = null,
    var isActive: Boolean? = true,

    var services: List<AppointmentDetailDTO>? = null
) : Serializable {
    constructor(apm: Appointment) : this(
        id = apm.id,
        empReceivedId = apm.empReceivedId,
        resourceId = apm.resourceId,
        referrer = apm.referrer,
        phoneBooking = apm.phoneBooking,
        timeBooking = apm.timeBooking,
        customerId = apm.customerId,
        customerName = apm.customerName,
        dateOfBirth = apm.dateOfBirth,
        yearOfBirth = apm.yearOfBirth,
        age = apm.age,
        genderId = apm.genderId,
        customerPhone = apm.customerPhone,
        customerEmail = apm.customerEmail,
        customerSocial = apm.customerSocial,
        customerAdd = apm.customerAdd,
        customerAddId = apm.customerAddId,
        customerFullAdd = apm.customerFullAdd,
        registerType = apm.registerType,
        timeAppointment = apm.timeAppointment,
        note = apm.note,
        status = apm.status,
        timeAccept = apm.timeAccept,
        isActive = apm.isActive,
    )

    constructor(projection: AppointmentProjection) : this(
        id = projection.getId(),
        empReceivedId = projection.getEmpReceivedId(),
        resourceId = projection.getResourceId(),
        referrer = projection.getReferrer(),
        phoneBooking = projection.getPhoneBooking(),
        timeBooking = projection.getTimeBooking(),
        customerId = projection.getCustomerId(),
        customerName = projection.getCustomerName(),
        dateOfBirth = projection.getDateOfBirth(),
        yearOfBirth = projection.getYearOfBirth(),
        age = projection.getAge(),
        genderId = projection.getGenderId(),
        customerPhone = projection.getCustomerPhone(),
        customerEmail = projection.getCustomerEmail(),
        customerSocial = projection.getCustomerSocial(),
        customerAdd = projection.getCustomerAdd(),
        customerAddId = projection.getCustomerAddId(),
        customerFullAdd = projection.getCustomerFullAdd(),
        registerType = projection.getRegisterType(),
        timeAppointment = projection.getTimeAppointment(),
        note = projection.getNote(),
        timeAccept = projection.getTimeAccept(),
        isActive = projection.getIsActive(),
    ) {
        genderName = projection.getGenderName()
        empReceivedName = projection.getEmpReceivedName()
        resourceName = projection.getResourceName()
        status = AppointmentStatus.entries.firstOrNull { it.ordinal == projection.getStatus() }
    }
}