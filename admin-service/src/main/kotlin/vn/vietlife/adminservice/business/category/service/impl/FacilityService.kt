package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.*
import vn.vietlife.adminservice.business.category.repository.FacilityRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class FacilityService(repository: FacilityRepository) : ACategoryService<Facility>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.FACILITY
}
