package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceClass
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ServiceClassRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceClassService(
    override val repository: ServiceClassRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ServiceClass>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_CLASS


    override fun validateCreate(entity: ServiceClass): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

}