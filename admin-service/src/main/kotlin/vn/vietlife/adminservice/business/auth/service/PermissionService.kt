package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.redisson.api.RedissonClient
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.dto.request.CopyUserPermissionRequest
import vn.vietlife.adminservice.business.auth.dto.request.CustomUserPermissionRequest
import vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse
import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.auth.repository.*
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.UserRole
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.MenuRepository
import vn.vietlife.adminservice.business.category.repository.UserRoleRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.impl.ActionService
import vn.vietlife.adminservice.business.category.service.impl.UserService
import vn.vietlife.core.constant.user.UserType
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
open class PermissionService(
    override val repository: PermissionRepository, objectMapper: ObjectMapper,
    private val userRoleMenuActionRepository: UserRoleMenuActionRepository,
    private val roleMenuActionRepository: RoleMenuActionRepository,
    private val rolePermissionRepository: RolePermissionRepository,
    private val resourceRepository: ResourceRepository,
    private val menuRepository: MenuRepository,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val userService: UserService,
    private val actionService: ActionService,
    private val redissonClient: RedissonClient,
    private val requestUtils: RequestUtils,
    private val userRoleRepository: UserRoleRepository,
    private val roleRepository: RoleRepository,
) : ACategoryService<Permission>(
    repository,
    objectMapper
) {
    // Self-injection để tránh self-invocation issue với @Transactional
    @Autowired
    @Lazy
    private lateinit var self: PermissionService
    val PERMISSION_MENU_CACHE_INVALIDATE_TOPIC = "permission-menu-cache-invalidate"
    override val categoryType: CategoryType
        get() = CategoryType.PERMISSION

    override fun validateCreate(entity: Permission): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    override fun afterAudit(entity: Permission) {
        println("[PermissionService] afterAudit called for Permission: id=${entity.id}, actionId=${entity.actionId}, resourceId=${entity.resourceId}")

        // Reload Permission từ DB để đảm bảo có id sau khi save
        val savedPermission = if (entity.id != null) {
            repository.findById(entity.id!!).orElse(entity)
        } else {
            entity
        }

        // Sync RoleMenuAction khi Permission được tạo/cập nhật
        // Sử dụng self-injection để gọi qua proxy và áp dụng @Transactional
        self.syncRoleMenuActionsForPermission(savedPermission)
        // Sync UserRoleMenuAction
        userRoleMenuActionService.syncUserRoleMenuActions()
    }

    /**
     * Tự động sync RoleMenuAction khi Permission được tạo/cập nhật
     * Logic:
     * 1. Tìm các Role có Permission này (qua RolePermission)
     * 2. Tìm các Menu thuộc Resource của Permission này
     * 3. Thêm RoleMenuAction cho các cặp (role, menu, action)
     */
    @Transactional
    protected fun syncRoleMenuActionsForPermission(permission: Permission) {
        println("[PermissionService] syncRoleMenuActionsForPermission: id=${permission.id}, actionId=${permission.actionId}, resourceId=${permission.resourceId}, isDeleted=${permission.isDeleted}, isActive=${permission.isActive}")

        // Kiểm tra permission có đầy đủ thông tin và chưa bị xóa
        if (permission.id == null || permission.actionId == null || permission.resourceId == null) {
            println("[PermissionService] syncRoleMenuActionsForPermission: Missing required fields, skipping")
            return
        }

        // Bỏ qua nếu Permission đã bị xóa hoặc không active
        if (permission.isDeleted == true || !permission.isActive) {
            println("[PermissionService] syncRoleMenuActionsForPermission: Permission is deleted or inactive (isDeleted=${permission.isDeleted}, isActive=${permission.isActive}), skipping")
            return
        }

        // 1. Tìm các Role có Permission này
        val rolePermissions = rolePermissionRepository.findByIdPermissionId(permission.id!!)
        println("[PermissionService] syncRoleMenuActionsForPermission: Found ${rolePermissions.size} role(s) with this permission")
        if (rolePermissions.isEmpty()) {
            println("[PermissionService] syncRoleMenuActionsForPermission: No roles found with this permission, skipping")
            return // Không có role nào có permission này
        }

        // 2. Kiểm tra Resource có tồn tại không
        val resource = resourceRepository.findById(permission.resourceId!!).orElse(null)
        if (resource == null) {
            println("[PermissionService] syncRoleMenuActionsForPermission: Resource not found (resourceId=${permission.resourceId}), skipping")
            return
        }
        println("[PermissionService] syncRoleMenuActionsForPermission: Resource found - code=${resource.code}, name=${resource.name}")

        // 3. Tìm các Menu thuộc Resource của Permission này
        val menus = menuRepository.findByIsActiveTrueAndIsDeletedFalse()
            .filter { it.resourceId == permission.resourceId }
        println("[PermissionService] syncRoleMenuActionsForPermission: Found ${menus.size} menu(s) for resourceId=${permission.resourceId} (resource: ${resource.code})")
        if (menus.isEmpty()) {
            println("[PermissionService] syncRoleMenuActionsForPermission: ⚠️ WARNING - No menus found for resourceId=${permission.resourceId} (resource: ${resource.code}). This is normal if the resource doesn't have any menus (e.g., API-only permissions). Skipping RoleMenuAction sync.")
            return // Không có menu nào thuộc resource này - có thể là bình thường nếu resource không có menu
        }

        // 4. Tạo RoleMenuAction cho các cặp (role, menu, action) và lọc bỏ các record đã tồn tại
        val toInsert = rolePermissions.flatMap { rolePermission ->
            val roleId = rolePermission.id.roleId
            menus.mapNotNull { menu ->
                val menuId = menu.id!!
                val actionId = permission.actionId!!

                // Kiểm tra xem đã tồn tại chưa
                if (roleMenuActionRepository.existsByRoleIdAndMenuIdAndActionId(roleId, menuId, actionId)) {
                    null // Đã tồn tại, bỏ qua
                } else {
                    RoleMenuAction(
                        id = null,
                        roleId = roleId,
                        menuId = menuId,
                        actionId = actionId
                    )
                }
            }
        }

        println("[PermissionService] syncRoleMenuActionsForPermission: Will insert ${toInsert.size} RoleMenuAction record(s)")

        // 5. Lưu vào DB
        if (toInsert.isNotEmpty()) {
            val saved = roleMenuActionRepository.saveAll(toInsert)
            println("[PermissionService] syncRoleMenuActionsForPermission: Successfully saved ${saved.size} RoleMenuAction record(s)")
        } else {
            println("[PermissionService] syncRoleMenuActionsForPermission: No new records to insert (all already exist)")
        }
    }

    /**
     * Sync RoleMenuAction cho tất cả Permission thuộc một Resource
     * Public method để các service khác có thể gọi
     */
    @Transactional
    fun syncRoleMenuActionsForResource(resourceId: UUID) {
        println("[PermissionService] syncRoleMenuActionsForResource: resourceId=$resourceId")

        // Lấy tất cả Permission thuộc Resource này (query trực tiếp từ DB)
        val permissions = repository.findByResourceIdAndIsDeletedFalseAndIsActiveTrue(resourceId)

        println("[PermissionService] syncRoleMenuActionsForResource: Found ${permissions.size} permission(s) for resourceId=$resourceId")

        // Sync RoleMenuAction cho từng Permission
        permissions.forEach { permission ->
            if (permission.actionId != null && permission.resourceId != null) {
                self.syncRoleMenuActionsForPermission(permission)
            }
        }

        println("[PermissionService] syncRoleMenuActionsForResource: Completed syncing ${permissions.size} permission(s)")
    }

    fun getAllActive() = repository.findAllActive()

    @Transactional
    fun saveRoleMenuAction(roleId: UUID, menuActions: Map<UUID, List<String>>) {
        val mapActions = actionService.getAllActions().associateBy({ it.code }, { it.id })
        val menuActionsIds = menuActions.mapValues { (_, action) -> action.mapNotNull { mapActions[it] } }

        // 1. Lưu RoleMenuAction (chỉ cho role này)
        val roleMenuActions = menuActionsIds.flatMap { (menuId, actionIds) ->
            actionIds.map { actionId -> RoleMenuAction(null, roleId, menuId, actionId) }
        }

        // Xóa RoleMenuAction cũ của role này
        roleMenuActionRepository.deleteAll(getRoleMenuActionByRoleId(roleId))
        // Lưu RoleMenuAction mới
        roleMenuActionRepository.saveAll(roleMenuActions)

        // 2. Sync UserRoleMenuAction cho tất cả users có role này
        // ✅ Không xóa/tạo lại trực tiếp, mà gọi sync để đảm bảo:
        // - Không ảnh hưởng đến permissions từ role khác của user
        // - Không ảnh hưởng đến custom permissions
        // - Sync đúng theo baseline từ RolePermission
        userRoleMenuActionService.syncUserRoleMenuActions()

        // 3. Invalidate cache cho tất cả users có role này
        val users = userService.getUserByRole(roleId)
        val siteId = requestUtils.getSiteId()
        val userMenus = users.flatMap { user ->
            menuActionsIds.keys.map { menuId ->
                mutableMapOf(
                    UserRoleMenuAction::userId.name to user.id!!,
                    UserRoleMenuAction::menuId.name to menuId,
                    "siteId" to siteId,
                )
            }
        }

        if (userMenus.isNotEmpty()) {
            val topic = redissonClient.getTopic(PERMISSION_MENU_CACHE_INVALIDATE_TOPIC)
            topic.publish(objectMapper.writeValueAsString(userMenus))
        }
    }

    fun getRoleMenuActionByRoleId(roleId: UUID) = roleMenuActionRepository.findByRoleId(roleId)
    fun getRoleMenuActionByRole(roleId: UUID) = roleMenuActionRepository.findByRole(roleId)

    fun getUserRoleMenuAction(userId: UUID): List<UserRoleMenuActionResponse> {
        val siteId = requestUtils.getSiteId()
        if (siteId == null) {
            println("[PermissionService] getUserRoleMenuAction: Missing siteId in request, returning empty actions for userId=$userId")
            return emptyList()
        }
        return userRoleMenuActionRepository.findByUserIdAndSiteId(userId, siteId)
    }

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
        val siteId = requestUtils.getSiteId()
        if (siteId == null) {
            println("[PermissionService] getUserRoleMenuAction(menu): Missing siteId in request, returning empty actions for userId=$userId, menuId=$menuId")
            return emptyList()
        }
        return userRoleMenuActionRepository.findByUserIdAndMenuIdAndSiteId(userId, menuId, siteId)
    }

    /**
     * Lấy danh sách actions của user cho một resource cụ thể
     * ✅ Resource-based: Check permission theo Resource thay vì Menu
     *
     * @param userId User ID
     * @param resourceCode Resource code (ví dụ: "USER", "ROLE")
     * @return Danh sách action codes (ví dụ: ["VIEW", "ADD", "EDIT"])
     */
    fun getUserResourceActions(userId: UUID, resourceCode: String): List<String> {
        val user = userService.getById(userId)

        // System admin có tất cả actions
        if (user.userType == UserType.SYSTEM_ADMIN) {
            return actionService.getAllActions().mapNotNull { it.code }
        }
        
        val siteId = requestUtils.getSiteId()
        if (siteId == null) {
            println("[PermissionService] getUserResourceActions: Missing siteId in request, returning empty actions for userId=$userId, resourceCode=$resourceCode")
            return emptyList()
        }

        // Tìm Resource theo code
        val resource = resourceRepository.findByCode(resourceCode)
        if (resource == null || resource.id == null) {
            println("[PermissionService] getUserResourceActions: Resource not found with code=$resourceCode")
            return emptyList()
        }

        // Lấy UserRoleMenuAction theo resourceId
        val userRoleMenuActions = userRoleMenuActionRepository.findByUserIdAndResourceIdAndSiteId(userId, resource.id!!, siteId)

        // Extract unique action codes
        val actionCodes = userRoleMenuActions
            .mapNotNull { it.action }
            .distinct()
            .sorted()

        println("[PermissionService] getUserResourceActions: userId=$userId, siteId=$siteId, resourceCode=$resourceCode, resourceId=${resource.id}, found ${actionCodes.size} action(s): $actionCodes")

        return actionCodes
    }

    /**
     * Tạo/cập nhật custom permissions cho user
     * Custom permissions sẽ ghi đè default permissions từ role
     *
     * Logic:
     * 1. Lấy baseline permissions từ role (từ RolePermission → Permission → Resource → Menu)
     * 2. So sánh với permissions user muốn cấu hình
     * 3. Nếu giống hệt → không tạo custom, xóa custom cũ (để sync tự động xử lý)
     * 4. Nếu khác → tạo custom permissions
     * 5. Invalidate cache
     */
    @Transactional
    fun saveCustomUserPermissions(request: CustomUserPermissionRequest) {
        val actionMap = actionService.getAllActions().associateBy { it.code }
        val menuPermissionsMap = request.menuPermissions ?: emptyMap()

        if (menuPermissionsMap.isEmpty()) {
            println("[PermissionService] saveCustomUserPermissions: No menu permissions to save")
            return
        }

        println("[PermissionService] saveCustomUserPermissions: Processing ${menuPermissionsMap.size} menu(s) for userId=${request.userId}, roleId=${request.roleId}")

        val allCustomPermissions = mutableListOf<UserRoleMenuAction>()
        val menusToInvalidate = mutableListOf<UUID>()

        // Xử lý từng menu
        menuPermissionsMap.forEach { (menuId, actionCodes) ->
            menusToInvalidate.add(menuId)

            // 1. Xóa custom permissions cũ cho (userId, roleId, menuId)
            val existingCustom = userRoleMenuActionRepository.findAll()
                .filter {
                    it.userId == request.userId
                            && it.roleId == request.roleId
                            && it.menuId == menuId
                            && it.isCustom
                }
            if (existingCustom.isNotEmpty()) {
                println("[PermissionService] saveCustomUserPermissions: Removing ${existingCustom.size} custom permission(s) for userId=${request.userId}, roleId=${request.roleId}, menuId=$menuId")
                userRoleMenuActionRepository.deleteAll(existingCustom)
            }

            // 2. Lấy baseline permissions từ role (từ RolePermission → Permission → Resource → Menu)
            val baselineActionIds = getBaselineActionIdsFromRole(request.roleId, menuId)
            val requestedActionIds = actionCodes
                .mapNotNull { actionCode -> actionMap[actionCode]?.id }
                .toSet()

            println("[PermissionService] saveCustomUserPermissions: MenuId=$menuId, Baseline from role: ${baselineActionIds}, Requested: ${requestedActionIds}")

            // 3. So sánh: Nếu giống hệt với baseline → không tạo custom
            if (baselineActionIds == requestedActionIds) {
                println("[PermissionService] saveCustomUserPermissions: MenuId=$menuId - Requested permissions match baseline from role. No custom permissions needed.")
            } else {
                // 4. Khác với baseline → tạo custom permissions
                println("[PermissionService] saveCustomUserPermissions: MenuId=$menuId - Requested permissions differ from baseline. Creating custom permissions.")
                val newCustomPermissions = requestedActionIds.map { actionId ->
                    UserRoleMenuAction(
                        userId = request.userId,
                        roleId = request.roleId,
                        menuId = menuId,
                        actionId = actionId,
                        isActive = request.isActive,
                        isCustom = true  // ✅ Đánh dấu là custom permission
                    )
                }
                allCustomPermissions.addAll(newCustomPermissions)
            }
        }

        // 5. Lưu tất cả custom permissions cùng lúc
        if (allCustomPermissions.isNotEmpty()) {
            userRoleMenuActionRepository.saveAll(allCustomPermissions)
            println("[PermissionService] saveCustomUserPermissions: Created ${allCustomPermissions.size} custom permission(s) for ${menuPermissionsMap.size} menu(s)")
        }

        // 6. Gọi sync để đảm bảo default permissions được tạo đúng cho các menu không có custom
        userRoleMenuActionService.syncUserRoleMenuActions()

        // 7. Invalidate cache cho tất cả menu đã xử lý
        val siteId = requestUtils.getSiteId()
        val userMenus = menusToInvalidate.map { menuId ->
            mutableMapOf(
                "userId" to request.userId,
                "menuId" to menuId,
                "siteId" to siteId
            )
        }

        if (userMenus.isNotEmpty()) {
            val topic = redissonClient.getTopic(PERMISSION_MENU_CACHE_INVALIDATE_TOPIC)
            topic.publish(objectMapper.writeValueAsString(userMenus))
        }
    }

    /**
     * Lấy baseline action IDs từ role cho một menu cụ thể
     * Logic: RolePermission → Permission → Resource → Menu
     */
    private fun getBaselineActionIdsFromRole(roleId: UUID, menuId: UUID): Set<UUID> {
        // 1. Lấy menu để biết resourceId
        val menu = menuRepository.findById(menuId).orElse(null) ?: return emptySet()
        val resourceId = menu.resourceId ?: return emptySet()

        // 2. Lấy tất cả RolePermission của role này
        val rolePermissions = rolePermissionRepository.findByIdRoleId(roleId)

        // 3. Lấy tất cả Permission thuộc Resource này
        val permissions = repository.findByResourceIdAndIsDeletedFalseAndIsActiveTrue(resourceId)

        // 4. Tìm các Permission có trong RolePermission và thuộc Resource của menu
        val baselineActionIds = rolePermissions
            .mapNotNull { rp -> permissions.find { it.id == rp.id.permissionId } }
            .mapNotNull { it.actionId }
            .toSet()

        return baselineActionIds
    }

    /**
     * Cleanup duplicate records trong sys_user_role_menu_action
     */
    fun cleanupDuplicates() {
        userRoleMenuActionService.cleanupAllDuplicates()
    }

    @Transactional
    fun deleteSysRoleMenuActionPermissions(roleId: UUID) {
        val delete = getRoleMenuActionByRoleId(roleId)
        if(delete.isNotEmpty()) {
            roleMenuActionRepository.deleteAll(delete)
        }
        userRoleMenuActionService.deletePermissionFromRole(roleId)
    }

    @Transactional
    fun copyUserPermissions(request: CopyUserPermissionRequest) {

        //delete old permission from user_role_menu_action
        val copyToUserId = request.copyToUserId
        val copyFromUserId = request.copyFromUserId
        val roleIdSetNew = mutableSetOf<UUID>()

        if (copyToUserId == null || copyFromUserId == null) return
        val copyToUserList = userRoleMenuActionRepository.findUserRoleMenuActionByUserId(copyToUserId)
        val copyFromUserList = userRoleMenuActionRepository.findAllByUserId(copyFromUserId)
        if(copyToUserList.isNotEmpty()) {
            userRoleMenuActionRepository.deleteAll(copyToUserList)
        }

        val entities = copyFromUserList.map { req ->
            roleIdSetNew.add(req.roleId)
            UserRoleMenuAction(
                userId = copyToUserId,
                roleId = req.roleId,
                menuId = req.menuId,
                actionId = req.actionId,
                isActive = req.isActive,
                isCustom = req.isCustom
            )
        }

        if(entities.isNotEmpty()) {
            userRoleMenuActionRepository.saveAll(entities)
            updateSysUserRole(copyToUserId, roleIdSetNew)
        }
    }

    @Transactional
    fun deleteUserPermissions(userId: UUID) {
        val delete = userRoleMenuActionRepository.findUserRoleMenuActionByUserId(userId)
        if(delete.isNotEmpty()) {
            userRoleMenuActionRepository.deleteAll(delete)
        }
    }

    fun updateSysUserRole(copyToUserId: UUID, roleIdSetNew: Set<UUID>) {

        val existingRoleIds = userRoleRepository
            .findByUserId(copyToUserId)
            .mapTo(mutableSetOf()) { it.roleId }

        val mapRoleIdSiteId: Map<UUID, UUID?> =
            roleRepository.findByIdIn(roleIdSetNew.toList())
                .mapNotNull { role ->
                    role.id?.let { id ->
                        id to role.siteId
                    }
                }
                .toMap()

        val newEntities = roleIdSetNew
            .asSequence()
            .filterNot { it in existingRoleIds }
            .map {
                UserRole(
                    id = null,
                    userId = copyToUserId,
                    roleId = it,
                    siteId = mapRoleIdSiteId[it]
                )
            }
            .toList()

        if (newEntities.isNotEmpty()) {
            userRoleRepository.saveAll(newEntities)
        }
    }

}
