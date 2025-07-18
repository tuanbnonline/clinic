package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ActionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ActionService(
    override val repository: ActionRepository, objectMapper: ObjectMapper
) : ACategoryService<Action>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.ACTION

    override fun validateCreate(entity: Action): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}
