package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository

@Service
class ServicePriceHistoryService(
   private val repository: ServicePriceHistoryRepository,
) {

   fun searchFull(request: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceHistory> {
      return repository.searchFull(request, pageable)
   }
}
