package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServicePriceService(
    repository: ServicePriceRepository,
    objectMapper: ObjectMapper
) : ACategoryService<ServicePrice>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE
}