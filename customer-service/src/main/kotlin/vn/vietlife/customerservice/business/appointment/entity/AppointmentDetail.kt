package vn.vietlife.customerservice.business.appointment.entity

import jakarta.persistence.*

@Entity
@Table(name = "appointment_detail")
class AppointmentDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var appointmentId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var empService: Long? = null,
    var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) {
}