package vn.vietlife.customerservice.mobile.business.appointment.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.CreateAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.SearchAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.dto.response.SearchAppointmentResponse
import vn.vietlife.customerservice.mobile.business.appointment.mapper.AppointmentMapper
import vn.vietlife.customerservice.mobile.business.appointment.repository.MobileAppointmentRepository
import vn.vietlife.utils.DateRangeUtils

@Service
@Transactional
class MobileAppointmentService (
    private val mobileAppointmentRepository: MobileAppointmentRepository,
)  {

    fun search(request: SearchAppointmentRequest, pageable: Pageable): Page<SearchAppointmentResponse> {
        val (fromDate, toDate) =
            DateRangeUtils.toDateTimeRange(
                request.appointmentFromDate,
                request.appointmentToDate
            )

        return mobileAppointmentRepository.search(fromDate, toDate, request, pageable)
            .map { SearchAppointmentResponse.from(it) }
    }

    fun create(request: CreateAppointmentRequest): Appointment {
        val entity = AppointmentMapper.toEntity(request)
        return mobileAppointmentRepository.save(entity)
    }

}