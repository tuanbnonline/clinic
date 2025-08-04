package vn.vietlife.customerservice.business.appointment.dto.response.projection

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.appointment.entity.Appointment}
 */
interface AppointmentProjection {
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): Long?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdatedBy(): Long?
    fun getId(): Long?
    fun getEmpReceivedId(): Long?
    fun getEmpReceivedName(): String?
    fun getResourceId(): Long?
    fun getResourceName(): String?
    fun getReferrer(): Long?
    fun getReferrerName(): String?
    fun getPhoneBooking(): String?
    fun getTimeBooking(): LocalDateTime?
    fun getCustomerId(): Long?
    fun getCustomerName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getYearOfBirth(): Int?
    fun getAge(): Int?
    fun getGenderId(): Long?
    fun getGenderName(): String?
    fun getCustomerPhone(): String?
    fun getCustomerEmail(): String?
    fun getCustomerSocial(): String?
    fun getCustomerAdd(): String?
    fun getCustomerAddId(): Long?
    fun getCustomerFullAdd(): String?
    fun getRegisterType(): Long?
    fun getTimeAppointment(): LocalDateTime?
    fun getNote(): String?
    fun getStatus(): Int?
    fun getTimeAccept(): LocalDateTime?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getServiceDoctor(): String?
    fun getAppointmentResult(): Boolean?
    fun getDoctorNames(): String?
}