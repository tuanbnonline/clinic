package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryProjection
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository

@Service
class ServicePriceHistoryService(
    private val repository: ServicePriceHistoryRepository,
) {

    fun searchFull(request: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceHistoryFullDTO> {
        return repository.searchFull(request, pageable)
    }

    fun searchFullV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceHistoryProjection> {

        return repository.searchFullV2(request, pageable)
    }

    fun searchFullV3(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceHistoryProjection> {

        return repository.searchFullV3(request, pageable)
    }
}
