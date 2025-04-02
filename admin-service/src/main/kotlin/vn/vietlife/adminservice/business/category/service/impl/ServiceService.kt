package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.ServiceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.entity.Service as ServiceEntity

@Service
class ServiceService(repository: ServiceRepository) : ACategoryService<ServiceEntity>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE
}