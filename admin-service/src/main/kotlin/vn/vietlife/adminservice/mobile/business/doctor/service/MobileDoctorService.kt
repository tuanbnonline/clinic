package vn.vietlife.adminservice.mobile.business.doctor.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.mobile.business.doctor.dto.response.SearchDoctorResponse
import vn.vietlife.adminservice.mobile.business.doctor.repository.MobileDoctorRepository

@Service
@Transactional
class MobileDoctorService(
    private val mobileDoctorRepository: MobileDoctorRepository,
)  {

    fun search(pageable: Pageable): Page<SearchDoctorResponse> {
        return mobileDoctorRepository.search(pageable)
            .map { SearchDoctorResponse.from(it) }
    }

}