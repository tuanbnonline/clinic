package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.service.UserRoleMenuActionService
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.UserRole
import vn.vietlife.adminservice.business.category.repository.UserRoleRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class UserRoleService(
    repository: UserRoleRepository,
    objectMapper: ObjectMapper,
    private val userRoleMenuActionService: UserRoleMenuActionService,
) : ACategoryService<UserRole>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.USER_ROLE

    override fun afterAudit(entity: UserRole) {
        userRoleMenuActionService.syncUserRoleMenuActions()
    }
}
