package vn.vietlife.customerservice.business.appointment.dto.response.projection

import vn.vietlife.core.constant.customer.AppointmentStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.appointment.entity.Appointment}
 */
interface AppointmentProjection {
    fun getId(): UUID?
    fun getEmpReceivedId(): UUID?
    fun getEmpReceivedName(): String?
    fun getResourceId(): UUID?
    fun getResourceName(): String?
    fun getReferrer(): UUID?
    fun getReferrerName(): String?
    fun getPhoneBooking(): String?
    fun getTimeBooking(): LocalDateTime?
    fun getCustomerId(): UUID?
    fun getCustomerName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getYearOfBirth(): Int?
    fun getAge(): Int?
    fun getGenderId(): UUID?
    fun getGenderName(): String?
    fun getCustomerPhone(): String?
    fun getCustomerEmail(): String?
    fun getCustomerSocial(): UUID?
    fun getCustomerSocialName(): String?
    fun getCustomerAdd(): String?
    fun getCustomerAddId(): UUID?
    fun getCustomerFullAdd(): String?
    fun getRegisterType(): UUID?
    fun getTimeAppointment(): LocalDateTime?
    fun getNote(): String?
    fun getStatus(): AppointmentStatus?
    fun getTimeAccept(): LocalDateTime?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getServiceDoctor(): String?
    fun getAppointmentResult(): Boolean?
    fun getDoctorNames(): String?
    fun getCustomerSocialChannelId(): UUID?
    fun getAcceptedByName(): String?
    fun getAcceptedBy(): UUID?
    fun getCanceledByName(): String?
    fun getCanceledBy(): UUID?
    fun getCanceledAt(): LocalDateTime?
}