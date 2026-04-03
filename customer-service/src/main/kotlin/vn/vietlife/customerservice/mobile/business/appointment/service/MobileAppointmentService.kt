package vn.vietlife.customerservice.mobile.business.appointment.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.CreateAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.dto.response.SearchAppointmentResponse
import vn.vietlife.customerservice.mobile.business.appointment.mapper.AppointmentMapper
import vn.vietlife.customerservice.mobile.business.appointment.repository.MobileAppointmentRepository

@Service
@Transactional
class MobileAppointmentService (
    private val mobileAppointmentRepository: MobileAppointmentRepository,
)  {

    fun search(pageable: Pageable): Page<SearchAppointmentResponse> {
        return mobileAppointmentRepository.search(pageable)
            .map { SearchAppointmentResponse.from(it) }
    }

    fun create(@RequestBody request: CreateAppointmentRequest): Appointment {
        val entity = AppointmentMapper.toEntity(request)
        return mobileAppointmentRepository.save(entity)
    }

}