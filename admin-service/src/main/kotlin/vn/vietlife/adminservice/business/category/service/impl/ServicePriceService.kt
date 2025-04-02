package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.ServiceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.entity.Service as ServiceCategory

@Service
class ServicePriceService(repository: ServiceRepository) : ACategoryService<ServiceCategory>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE
}