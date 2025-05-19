package vn.vietlife.customerservice.business.appointment.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDetailDTO
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import vn.vietlife.customerservice.business.appointment.exception.AppointmentDetailNotFoundException
import vn.vietlife.customerservice.business.appointment.repository.AppointmentDetailRepository

@Service
@Transactional
class AppointmentDetailService(
    private val appointmentDetailRepository: AppointmentDetailRepository,
    private val modelMapper: ModelMapper,
) {

    fun create(appointmentId: Long, request: AppointmentRequestDetailDTO): AppointmentDetail {
        return appointmentDetailRepository.save(modelMapper.map(request, AppointmentDetail::class.java).apply {
            this.appointmentId = appointmentId
        })
    }

    fun createAll(appointmentId: Long, requests: List<AppointmentRequestDetailDTO>): List<AppointmentDetail> {
        return requests.map { request -> create(appointmentId, request) }

    }

    fun getAllByAppointmentId(appointmentId: Long): List<AppointmentDetail> {
        return appointmentDetailRepository.findByAppointmentIdAndIsActiveAndIsDeleted(appointmentId)
    }

    fun getById(id: Long): AppointmentDetail {
        return appointmentDetailRepository.findById(id).orElseThrow {
            AppointmentDetailNotFoundException(
                "notFound",
                "Appointment not found"
            )
        }
    }

    fun delete(id: Long): AppointmentDetail {
        return getById(id).run {
            isDeleted = true
            appointmentDetailRepository.save(this)
        }
    }

    fun deleteAllByAppointmentId(appointmentId: Long): MutableList<AppointmentDetail> {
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