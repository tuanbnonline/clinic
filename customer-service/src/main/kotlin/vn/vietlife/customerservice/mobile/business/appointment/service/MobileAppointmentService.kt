package vn.vietlife.customerservice.mobile.business.appointment.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.mobile.business.appointment.dto.response.SearchAppointmentResponse
import vn.vietlife.customerservice.mobile.business.appointment.repository.MobileAppointmentRepository

@Service
@Transactional
class MobileAppointmentService(
    private val mobileAppointmentRepository: MobileAppointmentRepository,
)  {

    fun search(pageable: Pageable): Page<SearchAppointmentResponse> {
        return mobileAppointmentRepository.search(pageable)
            .map { SearchAppointmentResponse.from(it) }
    }

}