package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MenuGroup
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.MenuGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MenuGroupService(
    override val repository: MenuGroupRepository, objectMapper: ObjectMapper
) : ACategoryService<MenuGroup>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.MENU_GROUP

    override fun validateCreate(entity: MenuGroup): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}
