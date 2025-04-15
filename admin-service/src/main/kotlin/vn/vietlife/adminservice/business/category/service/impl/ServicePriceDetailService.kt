package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository

@Service
class ServicePriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val objectMapper: ObjectMapper
) {
    fun search(dto: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceDetailFullDTO> {
        return repository.search(dto, pageable)
    }
}
