package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServicePriceDetailService(
    repository: ServicePriceDetailRepository,
    objectMapper: ObjectMapper
) : ACategoryService<ServicePriceDetail>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE_DETAIL
}
