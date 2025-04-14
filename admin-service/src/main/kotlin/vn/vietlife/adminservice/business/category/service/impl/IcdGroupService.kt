package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.IcdGroup
import vn.vietlife.adminservice.business.category.repository.IcdGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class IcdGroupService(
    override val repository: IcdGroupRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<IcdGroup>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.ICD_GROUP
}