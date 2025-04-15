package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository

@Service
class ServicePriceHistoryService(
   private val repository: ServicePriceHistoryRepository,
   private val objectMapper: ObjectMapper
) {


}
