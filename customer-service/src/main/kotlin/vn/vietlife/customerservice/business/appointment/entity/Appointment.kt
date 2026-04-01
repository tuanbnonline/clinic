package vn.vietlife.customerservice.business.appointment.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.AppointmentStatusEnumType
import vn.vietlife.core.constant.customer.AppointmentStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "APPOINTMENT", name = "Lịch hẹn khách hàng")
@Entity
@Table(schema = "hms", name = "appointments")
@EntityListeners(HasSiteIdEntityListener::class)
class Appointment(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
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
    var customerSocial: UUID? = null,
    var customerAdd: String? = null,
    var customerAddId: UUID? = null,
    var customerFullAdd: String? = null,
    var registerType: UUID? = null,
    var timeAppointment: LocalDateTime? = null,
    var note: String? = null,
    @Type(AppointmentStatusEnumType::class)
    @Column(columnDefinition = "hms.appointment_status")
    var status: AppointmentStatus? = AppointmentStatus.CREATING,
    var timeAccept: LocalDateTime? = null,
    var registerId: UUID? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var customerSocialChannelId: UUID? = null,
    //Doi tac lien ket
    var resourceBusinessPartnerId: UUID? = null,
    //
    var acceptedBy: UUID? = null,
    var canceledBy: UUID? = null,
    var canceledAt: LocalDateTime? = null,
    var registerAt: LocalDateTime? = null,
) : BaseEntity(), HasSiteIdEntity {
    fun clone(): Appointment {
        return Appointment(
            id = this.id,
            siteId = this.siteId,
            empReceivedId = this.empReceivedId,
            resourceId = this.resourceId,
            referrer = this.referrer,
            phoneBooking = this.phoneBooking,
            timeBooking = this.timeBooking,
            customerId = this.customerId,
            customerName = this.customerName,
            dateOfBirth = this.dateOfBirth,
            yearOfBirth = this.yearOfBirth,
            age = this.age,
            monthOld = this.monthOld,
            genderId = this.genderId,
            customerPhone = this.customerPhone,
            customerEmail = this.customerEmail,
            customerSocial = this.customerSocial,
            customerAdd = this.customerAdd,
            customerAddId = this.customerAddId,
            customerFullAdd = this.customerFullAdd,
            registerType = this.registerType,
            timeAppointment = this.timeAppointment,
            note = this.note,
            status = this.status,
            timeAccept = this.timeAccept,
            registerId = this.registerId,
            isActive = this.isActive,
            isDeleted = this.isDeleted,
            customerSocialChannelId = this.customerSocialChannelId,
            resourceBusinessPartnerId = this.resourceBusinessPartnerId,
        )
    }
}

