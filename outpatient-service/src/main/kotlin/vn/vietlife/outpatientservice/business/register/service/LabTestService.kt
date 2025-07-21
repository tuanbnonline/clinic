package vn.vietlife.outpatientservice.business.register.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.WaitingTestSearch
import vn.vietlife.outpatientservice.business.register.dto.response.projection.WaitingTestSearchProjection
import vn.vietlife.outpatientservice.business.register.repository.ClsSpecimenRepository

@Service
class LabTestService(val clsSpecimenRepository: ClsSpecimenRepository) {
    fun waitingTestSearch(searchModel: WaitingTestSearch, pageable: Pageable): Page<WaitingTestSearchProjection> {
        return clsSpecimenRepository.searchWaitingTest(searchModel, pageable)
    }
}