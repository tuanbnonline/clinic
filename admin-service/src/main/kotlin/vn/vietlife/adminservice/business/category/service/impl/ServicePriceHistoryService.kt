package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceMatrixPriceDTO
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository

@Service
class ServicePriceHistoryService(
   private val repository: ServicePriceHistoryRepository,
   private val objectMapper: ObjectMapper
) {
   fun getVersionByCspId(cspId: Long): Long {
      return repository.findFirstByCspId(cspId).version ?: 0
   }

   fun searchFull(
      dto: SearchServicePriceDetailRequestDTO,
      pageable: Pageable
   ): ServicePriceMatrixPriceDTO {
      val page = Pageable.unpaged()
      val rs = repository.searchFull(dto, page).content
      return ServicePriceMatrixPriceDTO(
         priceMatrix = rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
               list.associate { it.typePriceId to it.price }
            },
         oldPriceMatrix = rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
               list.associate { it.typePriceId to it.oldPrice }
            },
      )
   }
}
