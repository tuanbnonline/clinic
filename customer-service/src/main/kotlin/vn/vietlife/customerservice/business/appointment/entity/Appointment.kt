package vn.vietlife.customerservice.business.appointment.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "appointments")
class Appointment(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var empReceivedId: UUID? = null,
    var resourceId: UUID? = null,
    var referrer: UUID? = null,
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
    var registerType: UUID? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    var status: AppointmentStatus? = AppointmentStatus.CREATING,
    var timeAccept: LocalDateTime? = null,
    var registerId: UUID? = null,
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