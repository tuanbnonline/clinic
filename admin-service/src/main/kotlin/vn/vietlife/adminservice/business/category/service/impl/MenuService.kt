package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.repository.UserMenuPermissionRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Menu
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.MenuRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MenuService(
    override val repository: MenuRepository,
    private val userMenuPermissionRepository: UserMenuPermissionRepository,
    objectMapper: ObjectMapper
) : ACategoryService<Menu>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.MENU

    override fun validateCreate(entity: Menu): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun getAllActive() = repository.findAllActive()

    fun getUserMenus(siteId: Long, userId: Long) = userMenuPermissionRepository.findBySiteIdAndUserId(siteId, userId)
}
