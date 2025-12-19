package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.ResourceValidateException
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


    override fun create(entity: Resource): Resource {
        if (entity.code == null) {
            throw ResourceValidateException("codeEmpty", "Resource code is empty")
        }
        val resource = repository.findByCode(entity.code!!)
        if (resource != null) {
            entity.id = resource.id
            entity.isActive = true
        }

        return repository.save(entity)
    }
}
