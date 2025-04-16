package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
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
    fun search(
        dto: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Map<Long?, Map<Long?, ServicePriceDetailFullDTO>> {
        val rs = repository.searchFull(dto, pageable).content
        return rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
                list.associateBy { it.typePriceId }
            }
    }
//    fun searchDetail(dto: SearchServicePriceDetailRequestDTO,pageable: Pageable): Page<ServicePriceDetailFullDTO> {
//        return repository.searchDetail(dto, pageable)
//    }
}
