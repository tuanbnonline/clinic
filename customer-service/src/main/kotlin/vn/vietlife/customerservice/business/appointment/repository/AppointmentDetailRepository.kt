package vn.vietlife.customerservice.business.appointment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail

interface AppointmentDetailRepository : JpaRepository<AppointmentDetail, Long> {
    fun findByAppointmentIdAndIsActiveAndIsDeleted(
        appointmentId: Long,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<AppointmentDetail>

    fun findAllByAppointmentIdAndIsActiveAndIsDeleted(
        appointmentId: Long,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<AppointmentDetail>
}