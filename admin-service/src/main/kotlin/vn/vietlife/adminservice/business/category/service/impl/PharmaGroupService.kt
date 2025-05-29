package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaGroup
import vn.vietlife.adminservice.business.category.repository.PharmaGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class PharmaGroupService(
    override val repository: PharmaGroupRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaGroup>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_GROUP
}