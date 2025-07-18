package vn.vietlife.customerservice.business.appointment.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDetailDTO
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDTO
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDetailDTO
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjection
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import vn.vietlife.customerservice.business.appointment.repository.AppointmentRepository
import vn.vietlife.utils.number.NumberService
import java.time.LocalDateTime

@Service
@Transactional
class AppointmentService(
    private val appointmentRepository: AppointmentRepository,
    private val appointmentDetailService: AppointmentDetailService,
    private val modelMapper: ModelMapper,
    private val numberService: NumberService,
) {

    fun search(search: SearchAppointmentRequestDTO, pageable: Pageable): Page<AppointmentProjection> {
        return appointmentRepository.search(search, pageable)
    }

    fun getById(id: Long): Appointment {
        return appointmentRepository.findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id)
    }

    fun getByIdMoreDetail(id: Long): AppointmentDTO {
        val appointment = getById(id)
        val services = appointmentDetailService.getAllByAppointmentId(id)
        return AppointmentDTO(appointment).apply {
            this.services = services.map { AppointmentDetailDTO(it) }
        }
    }

    fun createAppointment(request: AppointmentRequestDTO): Appointment {
        //Update dich vu

        return appointmentRepository.save(
            modelMapper.map(request, Appointment::class.java)
        ).also {
            if (!request.services.isNullOrEmpty()) {
                createDetailAppointments(it.id!!, request.services!!)
            }
        }
    }

    fun updateAppointment(id: Long, request: AppointmentRequestDTO): Appointment {
        return getById(id).run {
            modelMapper.map(request, this)
            appointmentRepository.save(this)
        }.apply {
            updateDetailAppointment(id, request.services!!)
        }
    }

    fun createDetailAppointments(
        appointmentId: Long,
        services: List<AppointmentRequestDetailDTO>
    ): List<AppointmentDetail> {
        return appointmentDetailService.createAll(appointmentId, services)
    }

    //TODO: tối ưu bằng cách chỉ lưu những gì thay đổi
    fun updateDetailAppointment(appointmentId: Long, services: List<AppointmentRequestDetailDTO>) {
        appointmentDetailService.deleteAllByAppointmentId(appointmentId)
        createDetailAppointments(appointmentId, services)
    }

    fun confirmAppointment(id: Long): Appointment {
        return getById(id).apply {
            this.status = AppointmentStatus.CONFIRMED
            this.timeAccept = LocalDateTime.now()
            appointmentRepository.save(this)
        }
    }

    fun cancelAppointment(id: Long): Appointment {
        return getById(id).apply {
            this.status = AppointmentStatus.CANCELED
            appointmentRepository.save(this)
        }
    }

    fun deleteById(id: Long): Appointment {
        return getById(id).apply {
            this.isDeleted = true
            appointmentRepository.save(this)
        }
    }

    fun assignRegisterToAppointmentAndComplete(id: Long, registerId: Long): Appointment {
        return getById(id).run {
            this.registerId = registerId
            this.status = AppointmentStatus.COMPLETED
            appointmentRepository.save(this)
        }
    }

    fun getAllAppointmentByPatientId(patientId: Long, pageable: Pageable): Page<AppointmentProjection> {
        return appointmentRepository.getAppointmentByCustomerId(patientId, pageable)
    }

}