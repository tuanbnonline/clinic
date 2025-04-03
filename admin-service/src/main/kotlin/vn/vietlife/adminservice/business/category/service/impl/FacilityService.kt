package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Facility
import vn.vietlife.adminservice.business.category.repository.FacilityRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class FacilityService(
    repository: FacilityRepository,
    objectMapper: ObjectMapper
) : ACategoryService<Facility>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.FACILITY
}
