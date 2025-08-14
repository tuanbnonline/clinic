package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.auth.repository.PermissionRepository
import vn.vietlife.adminservice.business.auth.repository.RoleMenuActionRepository
import vn.vietlife.adminservice.business.auth.repository.UserRoleMenuActionRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.impl.UserService
import java.util.*

@Service
class PermissionService(
    override val repository: PermissionRepository, objectMapper: ObjectMapper,
    private val userRoleMenuActionRepository: UserRoleMenuActionRepository,
    private val roleMenuActionRepository: RoleMenuActionRepository,
    private val userService: UserService,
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

    fun getAllActive() = repository.findAllActive()

    @Transactional
    fun saveRoleMenuAction(roleId: UUID, menuActions: Map<UUID, List<String>>) {
        val roleMenuActions = menuActions.flatMap { (menuId, actions) ->
            actions.map { action -> RoleMenuAction(null, roleId, menuId, action) }
        }

        val users = userService.getUserByRole(roleId)
        val userRoleMenuActions = users.flatMap { user ->
            menuActions.flatMap { (menuId, actions) ->
                actions.map { action -> UserRoleMenuAction(null, user.id!!, roleId, menuId, action) }
            }
        }

        roleMenuActionRepository.deleteAll(getRoleMenuAction(roleId))
        userRoleMenuActionRepository.deleteAll(users.flatMap {
            userRoleMenuActionRepository.findByUserIdAndRoleId(
                it.id!!,
                roleId
            )
        })

        userRoleMenuActionRepository.saveAll(userRoleMenuActions)
        roleMenuActionRepository.saveAll(roleMenuActions)
    }

    fun getRoleMenuAction(roleId: UUID) = roleMenuActionRepository.findByRoleId(roleId)
    fun getUserRoleMenuAction(userId: UUID) = userRoleMenuActionRepository.findByUserId(userId)
    fun getUserRoleMenuAction(userId: UUID, menuId: UUID) =
        userRoleMenuActionRepository.findByUserIdAndMenuId(userId, menuId)

}
