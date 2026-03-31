package vn.vietlife.customerservice.business.appointment.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "appointment_detail")
class AppointmentDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var appointmentId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var empService: UUID? = null,
    var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) {
    fun clone(): AppointmentDetail {
        return AppointmentDetail(
            id = this.id,
            appointmentId = this.appointmentId,
            serviceGroupId = this.serviceGroupId,
            serviceId = this.serviceId,
            empService = this.empService,
            isDeleted = this.isDeleted,
            isActive = this.isActive,
        )
    }
}