package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.repository.MedicineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceGroupService(repository: MedicineRepository) : ACategoryService<ServicePrice>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_GROUP

}