package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServicePriceHistoryService(
    repository: ServicePriceHistoryRepository,
    objectMapper: ObjectMapper
) : ACategoryService<ServicePriceHistory>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE_HISTORY
}
