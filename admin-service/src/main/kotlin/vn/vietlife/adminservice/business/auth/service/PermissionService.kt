package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.redisson.api.RedissonClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse
import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.auth.repository.PermissionRepository
import vn.vietlife.adminservice.business.auth.repository.RoleMenuActionRepository
import vn.vietlife.adminservice.business.auth.repository.UserRoleMenuActionRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.impl.ActionService
import vn.vietlife.adminservice.business.category.service.impl.UserService
import vn.vietlife.core.constant.user.UserType
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class PermissionService(
    override val repository: PermissionRepository, objectMapper: ObjectMapper,
    private val userRoleMenuActionRepository: UserRoleMenuActionRepository,
    private val roleMenuActionRepository: RoleMenuActionRepository,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val userService: UserService,
    private val actionService: ActionService,
    private val redissonClient: RedissonClient,
    private val requestUtils: RequestUtils,
) : ACategoryService<Permission>(
    repository,
    objectMapper
) {
    val PERMISSION_MENU_CACHE_INVALIDATE_TOPIC = "permission-menu-cache-invalidate"
    override val categoryType: CategoryType
        get() = CategoryType.PERMISSION

    override fun validateCreate(entity: Permission): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun afterAudit(entity: Permission) {
        userRoleMenuActionService.syncUserRoleMenuActions()
    }

    fun getAllActive() = repository.findAllActive()

    @Transactional
    fun saveRoleMenuAction(roleId: UUID, menuActions: Map<UUID, List<String>>) {
        val mapActions = actionService.getAllActions().associateBy({ it.code }, { it.id })
        val menuActionsIds = menuActions.mapValues { (_, action) -> action.mapNotNull { mapActions[it] } }

        val roleMenuActions = menuActionsIds.flatMap { (menuId, actionIds) ->
            actionIds.map { actionId -> RoleMenuAction(null, roleId, menuId, actionId) }
        }

        val users = userService.getUserByRole(roleId)
        val userRoleMenuActions = users.flatMap { user ->
            menuActionsIds.flatMap { (menuId, actionIds) ->
                actionIds.map { actionId -> UserRoleMenuAction(null, user.id!!, roleId, menuId, actionId, true, true) }
            }
        }

        roleMenuActionRepository.deleteAll(getRoleMenuActionByRoleId(roleId))
        userRoleMenuActionRepository.deleteAll(users.flatMap {
            userRoleMenuActionRepository.findByUserIdAndRoleIdAndIsCustomFalse(
                it.id!!,
                roleId
            )
        })

        userRoleMenuActionRepository.saveAll(userRoleMenuActions)
        roleMenuActionRepository.saveAll(roleMenuActions)
        val siteId = requestUtils.getSiteId()
        val userMenus = userRoleMenuActions.map {
            mutableMapOf(
                UserRoleMenuAction::userId.name to it.userId,
                UserRoleMenuAction::menuId.name to it.menuId,
                "siteId" to siteId,
            )
        }

        val topic = redissonClient.getTopic(PERMISSION_MENU_CACHE_INVALIDATE_TOPIC)
        topic.publish(objectMapper.writeValueAsString(userMenus))
    }

    fun getRoleMenuActionByRoleId(roleId: UUID) = roleMenuActionRepository.findByRoleId(roleId)
    fun getRoleMenuActionByRole(roleId: UUID) = roleMenuActionRepository.findByRole(roleId)

    fun getUserRoleMenuAction(userId: UUID) = userRoleMenuActionRepository.findByUserId(userId)

    fun getUserRoleMenuAction(userId: UUID, menuId: UUID): List<UserRoleMenuActionResponse> {
        val user = userService.getById(userId)
        if (user.userType == UserType.SYSTEM_ADMIN) {
            val actions = actionService.getAllActions()
            return actions.map {
                UserRoleMenuActionResponse(
                    userId = userId,
                    menuId = menuId,
                    roleId = UUID.randomUUID(),
                    actionId = it.id!!,
                    action = it.code
                )
            }
        }
        return userRoleMenuActionRepository.findByUserIdAndMenuId(userId, menuId)
    }

    /**
     * Tạo/cập nhật custom permissions cho user
     * Custom permissions sẽ ghi đè default permissions từ role
     * 
     * Logic:
     * 1. Xóa tất cả custom permissions cũ cho (userId, roleId, menuId)
     * 2. Tạo custom permissions mới từ actionCodes
     * 3. Invalidate cache
     */
    @Transactional
    fun saveCustomUserPermissions(request: vn.vietlife.adminservice.business.auth.dto.request.CustomUserPermissionRequest) {
        val actionMap = actionService.getAllActions().associateBy { it.code }
        
        // 1. Xóa custom permissions cũ cho (userId, roleId, menuId)
        val existingCustom = userRoleMenuActionRepository.findAll()
            .filter { 
                it.userId == request.userId 
                    && it.roleId == request.roleId 
                    && it.menuId == request.menuId 
                    && it.isCustom 
            }
        userRoleMenuActionRepository.deleteAll(existingCustom)
        
        // 2. Tạo custom permissions mới
        val newCustomPermissions = request.actionCodes
            .mapNotNull { actionCode ->
                val action = actionMap[actionCode] ?: return@mapNotNull null
                UserRoleMenuAction(
                    userId = request.userId,
                    roleId = request.roleId,
                    menuId = request.menuId,
                    actionId = action.id!!,
                    isActive = request.isActive,
                    isCustom = true  // ✅ Đánh dấu là custom permission
                )
            }
        
        if (newCustomPermissions.isNotEmpty()) {
            userRoleMenuActionRepository.saveAll(newCustomPermissions)
        }
        
        // 3. Invalidate cache
        val siteId = requestUtils.getSiteId()
        val userMenus = listOf(
            mutableMapOf(
                "userId" to request.userId,
                "menuId" to request.menuId,
                "siteId" to siteId
            )
        )
        
        val topic = redissonClient.getTopic(PERMISSION_MENU_CACHE_INVALIDATE_TOPIC)
        topic.publish(objectMapper.writeValueAsString(userMenus))
    }

}
