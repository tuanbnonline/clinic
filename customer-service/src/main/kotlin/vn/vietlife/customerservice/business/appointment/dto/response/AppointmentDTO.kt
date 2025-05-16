package vn.vietlife.customerservice.business.appointment.dto.response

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
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var empReceivedId: Long? = null,
    var resourceId: Long? = null,
    var referrer: String? = null,
    var phoneBooking: String? = null,
    var timeBooking: LocalDateTime? = null,
    var customerId: Long? = null,
    var customerName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var age: Int? = null,
    var genderId: Long? = null,
    var customerPhone: String? = null,
    var customerEmail: String? = null,
    var customerSocial: String? = null,
    var customerAdd: String? = null,
    var customerAddId: Long? = null,
    var customerFullAdd: String? = null,
    var registerType: String? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    var status: AppointmentStatus? = AppointmentStatus.CREATING,
    var timeAccept: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false
) : Serializable {
    constructor(apm: Appointment) : this(
        apm.createdAt,
        apm.createdBy,
        apm.lastUpdateAt,
        apm.lastUpdateBy,
        apm.id,
        apm.empReceivedId,
        apm.resourceId,
        apm.referrer,
        apm.phoneBooking,
        apm.timeBooking,
        apm.customerId,
        apm.customerName,
        apm.dateOfBirth,
        apm.yearOfBirth,
        apm.age,
        apm.genderId,
        apm.customerPhone,
        apm.customerEmail,
        apm.customerSocial,
        apm.customerAdd,
        apm.customerAddId,
        apm.customerFullAdd,
        apm.registerType,
        apm.timeAppointment,
        apm.note,
        apm.status,
        apm.timeAccept,
        apm.isActive,
        apm.isDeleted,
    )
}