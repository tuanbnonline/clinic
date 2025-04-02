package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.category.repository.ServiceGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceGroupService(repository: ServiceGroupRepository) : ACategoryService<ServiceGroup>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_GROUP

}