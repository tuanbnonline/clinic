package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Resource
import vn.vietlife.adminservice.business.category.repository.ResourceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ResourceService(
    override val repository: ResourceRepository, objectMapper: ObjectMapper
) : ACategoryService<Resource>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.RESOURCE
}
