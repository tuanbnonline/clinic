package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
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
