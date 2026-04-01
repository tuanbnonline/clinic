package vn.vietlife.customerservice.business.appointment.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDetailDTO
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentDetailProjection
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import vn.vietlife.customerservice.business.appointment.exception.AppointmentDetailNotFoundException
import vn.vietlife.customerservice.business.appointment.repository.AppointmentDetailRepository
import java.util.*

@Service
@Transactional
class AppointmentDetailService(
    private val appointmentDetailRepository: AppointmentDetailRepository,
    private val modelMapper: ModelMapper,
) {

    fun create(appointmentId: UUID, request: AppointmentRequestDetailDTO): AppointmentDetail {
        return appointmentDetailRepository.save(modelMapper.map(request, AppointmentDetail::class.java).apply {
            this.appointmentId = appointmentId
        })
    }

    fun createAll(appointmentId: UUID, requests: List<AppointmentRequestDetailDTO>): List<AppointmentDetail> {
        return requests.map { request -> create(appointmentId, request) }

    }

    fun getAllDetailByAppointmentId(appointmentId: UUID): List<AppointmentDetailProjection> {
        return appointmentDetailRepository.getAllByAppointmentId(appointmentId)
    }

    fun getAllByAppointmentId(appointmentId: UUID): List<AppointmentDetail> {
        return appointmentDetailRepository.getAppointmentDetailsByAppointmentIdAndIsDeleted(appointmentId)
    }

    fun getById(id: UUID): AppointmentDetail {
        return appointmentDetailRepository.findById(id).orElseThrow {
            AppointmentDetailNotFoundException(
                "notFound",
                "Appointment not found"
            )
        }
    }

    fun delete(id: UUID): AppointmentDetail {
        return getById(id).run {
            isDeleted = true
            appointmentDetailRepository.save(this)
        }
    }

    fun deleteAllByAppointmentId(appointmentId: UUID): MutableList<AppointmentDetail> {
        return appointmentDetailRepository.findAllByAppointmentIdAndIsActiveAndIsDeleted(appointmentId)
            .map {
                it.isDeleted = true
                it
            }
            .run {
                appointmentDetailRepository.saveAll(this)
            }
    }
}