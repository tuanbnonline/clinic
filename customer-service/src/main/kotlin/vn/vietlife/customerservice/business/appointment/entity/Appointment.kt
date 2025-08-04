package vn.vietlife.customerservice.business.appointment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "appointments")
class Appointment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var empReceivedId: Long? = null,
    var resourceId: Long? = null,
    var referrer: Long? = null,
    var phoneBooking: String? = null,
    var timeBooking: LocalDateTime? = null,
    var customerId: Long? = null,
    var customerName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var age: Int? = null,
    var monthOld: Int? = null,
    var genderId: Long? = null,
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
    var registerId: Long? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {

}

enum class AppointmentStatus {
    CREATING,
    CONFIRMED,
    COMPLETED,
    CANCELED,
}