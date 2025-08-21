package vn.vietlife.customerservice.business.appointment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import java.util.*

interface AppointmentDetailRepository : JpaRepository<AppointmentDetail, UUID> {
    fun findByAppointmentIdAndIsActiveAndIsDeleted(
        appointmentId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<AppointmentDetail>

    fun findAllByAppointmentIdAndIsActiveAndIsDeleted(
        appointmentId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<AppointmentDetail>
}