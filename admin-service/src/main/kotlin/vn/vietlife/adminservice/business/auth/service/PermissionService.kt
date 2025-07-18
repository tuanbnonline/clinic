package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.auth.repository.PermissionRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class PermissionService(
    override val repository: PermissionRepository, objectMapper: ObjectMapper
) : ACategoryService<Permission>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.PERMISSION

    override fun validateCreate(entity: Permission): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun getAllActive( ) = repository.findAllActive()
}
