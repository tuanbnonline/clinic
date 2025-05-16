package vn.vietlife.customerservice.business.appointment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDTO
import vn.vietlife.customerservice.business.appointment.entity.Appointment

interface AppointmentRepository : JpaRepository<Appointment, Long> {

    @Query(
        """
        select new vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDTO(
            apm            
        )
        from Appointment apm
    """
    )
    fun search(search: SearchAppointmentRequestDTO, pageable: Pageable): Page<AppointmentDTO>

    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id: Long): Appointment
}