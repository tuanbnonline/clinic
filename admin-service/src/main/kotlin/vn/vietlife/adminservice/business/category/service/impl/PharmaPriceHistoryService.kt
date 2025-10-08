package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceHistoryFullDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceHistoryProjection
import vn.vietlife.adminservice.business.category.repository.PharmaPriceHistoryRepository

@Service
class PharmaPriceHistoryService(
    private val repository: PharmaPriceHistoryRepository,
) {

    fun searchFull(request: SearchPharmaPriceDetailRequestDTO, pageable: Pageable): Page<PharmaPriceHistoryFullDTO> {
        return repository.searchFull(request, pageable)
    }

    fun searchFullV2(
        request: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<PharmaPriceHistoryProjection> {
        return repository.searchFullV2(request, pageable)
    }
}
