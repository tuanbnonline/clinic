package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaResource
import vn.vietlife.pharmaservice.business.pharma.dto.response.PharmaResourceDTO
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaResourceRepository

@Service
class PharmaResourceService(
    private val pharmaResourceRepository: PharmaResourceRepository
) {

    fun search(search: SearchPharmaResource, pageable: Pageable): Page<PharmaResourceDTO> {
        return pharmaResourceRepository.search(search, pageable)

    }
}