package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.dto.response.RoleProjection
import vn.vietlife.adminservice.business.auth.entity.Role
import vn.vietlife.adminservice.business.auth.repository.RoleRepository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.impl.UserService
import vn.vietlife.utils.RequestUtils
import java.util.UUID

@Service
class RoleService(
    override val repository: RoleRepository, objectMapper: ObjectMapper,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val requestUtils: RequestUtils,
    private val userService: UserService,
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

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<RoleProjection> {
        val siteIdLogin = requestUtils.getSiteId()
        //val isAdmin = userService.isCurrentUserAdmin()
        return repository.searchCommonCustom(siteIdLogin, searchModel, pageable)
    }

    fun getRoleBySiteId(siteId: UUID): List<Role> {
        return repository.findBySiteIdAndIsDeletedFalseAndIsActiveTrue(siteId);
    }

    fun getListRole(): List<RoleProjection> {
        return repository.getListRole()
    }
}
