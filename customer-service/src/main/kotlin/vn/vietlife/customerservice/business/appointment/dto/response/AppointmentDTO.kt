package vn.vietlife.customerservice.business.appointment.dto.response

import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjectionDTO
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.appointment.entity.Appointment}
 */
data class AppointmentDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var empReceivedId: Long? = null,
    var empReceivedName: String? = null,
    var resourceId: Long? = null,
    var resourceName: String? = null,
    var referrer: Long? = null,
    var phoneBooking: String? = null,
    var timeBooking: LocalDateTime? = null,
    var customerId: Long? = null,
    var customerName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var age: Int? = null,
    var genderId: Long? = null,
    var genderName: String? = null,
    var customerPhone: String? = null,
    var customerEmail: String? = null,
    var customerSocial: String? = null,
    var customerAdd: String? = null,
    var customerAddId: Long? = null,
    var customerFullAdd: String? = null,
    var registerType: Long? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    var status: AppointmentStatus? = AppointmentStatus.CREATING,
    var timeAccept: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,

    var services: List<AppointmentDetailDTO>? = null
) : Serializable {
    constructor(apm: Appointment) : this(
        createdAt = apm.createdAt,
        createdBy = apm.createdBy,
        lastUpdatedAt = apm.lastUpdatedAt,
        lastUpdatedBy = apm.lastUpdatedBy,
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
        isDeleted = apm.isDeleted,
    )

    constructor(projection: AppointmentProjectionDTO) : this(
        createdAt = projection.getCreatedAt(),
        createdBy = projection.getCreatedBy(),
        lastUpdatedAt = projection.getLastUpdatedAt(),
        lastUpdatedBy = projection.getLastUpdatedBy(),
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
        isDeleted = projection.getIsDeleted(),
    ) {
        genderName = projection.getGenderName()
        empReceivedName = projection.getEmpReceivedName()
        resourceName = projection.getResourceName()
        status = AppointmentStatus.entries.firstOrNull { it.ordinal == projection.getStatus() }
    }
}