package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.Role
import vn.vietlife.adminservice.business.auth.repository.RoleRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class RoleService(
    override val repository: RoleRepository, objectMapper: ObjectMapper,
    private val userRoleMenuActionService: UserRoleMenuActionService
) : ACategoryService<Role>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.ROLE

    override fun validateCreate(entity: Role): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
    
    override fun afterAudit(entity: Role) {
        // Sync permissions khi Role được tạo/cập nhật
        // Role thay đổi sẽ ảnh hưởng đến RolePermission → RoleMenuAction và UserRoleMenuAction
        println("[RoleService] afterAudit: Syncing permissions for roleId=${entity.id}, code=${entity.code}")
        userRoleMenuActionService.syncUserRoleMenuActions()
    }
}
