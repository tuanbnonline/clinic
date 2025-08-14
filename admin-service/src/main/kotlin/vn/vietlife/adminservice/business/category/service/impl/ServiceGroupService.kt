package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ServiceGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class ServiceGroupService(
    override val repository: ServiceGroupRepository,
    objectMapper: ObjectMapper
) : ACategoryService<ServiceGroup>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_GROUP

    fun getGroupTypeName(groupId: UUID) = repository.getGroupTypeName(groupId) ?: ""

    override fun validateCreate(entity: ServiceGroup): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}