package vn.vietlife.adminservice.business.auth.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.auth.repository.*
import vn.vietlife.adminservice.business.category.repository.MenuRepository
import vn.vietlife.adminservice.business.category.repository.UserRoleRepository
import java.util.*

@Service
class UserRoleMenuActionService(
    private val userRoleMenuActionRepository: UserRoleMenuActionRepository,
    private val userRoleRepository: UserRoleRepository,
    private val rolePermissionRepository: RolePermissionRepository,
    private val roleMenuActionRepository: RoleMenuActionRepository,
    private val permissionRepository: PermissionRepository,
    private val resourceRepository: ResourceRepository,
    private val menuRepository: MenuRepository
) {
    /**
     * Cleanup toàn bộ duplicate records trong DB
     * Giữ lại 1 record cho mỗi key (userId, roleId, menuId, actionId)
     * Note: siteId không được lưu trong UserRoleMenuAction, nên chỉ group theo (userId, roleId, menuId, actionId)
     */
    @Transactional
    fun cleanupAllDuplicates() {
        println("[UserRoleMenuActionService] cleanupAllDuplicates: Starting cleanup of all duplicate records")
        
        // Lấy tất cả records và group theo key (không có siteId vì không lưu trong entity)
        val allRecords = userRoleMenuActionRepository.findAll()
        val groupedByKey = allRecords.groupBy { 
            // Key chỉ gồm userId, roleId, menuId, actionId (không có siteId)
            Triple(it.userId, it.roleId, Pair(it.menuId, it.actionId))
        }
        
        // Tìm và xóa duplicate
        val toDelete = mutableListOf<UserRoleMenuAction>()
        groupedByKey.forEach { (key, entries) ->
            if (entries.size > 1) {
                // Ưu tiên: custom active > custom inactive > non-custom active > non-custom inactive
                val customActive = entries.filter { it.isCustom && it.isActive }
                val customInactive = entries.filter { it.isCustom && !it.isActive }
                val nonCustomActive = entries.filter { !it.isCustom && it.isActive }
                val nonCustomInactive = entries.filter { !it.isCustom && !it.isActive }
                
                val toKeep = when {
                    customActive.isNotEmpty() -> customActive.first()
                    customInactive.isNotEmpty() -> customInactive.first()
                    nonCustomActive.isNotEmpty() -> nonCustomActive.first()
                    nonCustomInactive.isNotEmpty() -> nonCustomInactive.first()
                    else -> entries.first()
                }
                
                // Xóa tất cả entries còn lại
                entries.filter { it.id != toKeep.id }.forEach { toDelete.add(it) }
                
                println("[UserRoleMenuActionService] cleanupAllDuplicates: Found ${entries.size} duplicate entries for userId=${key.first}, roleId=${key.second}, menuId=${key.third.first}, actionId=${key.third.second}. Keeping 1, deleting ${entries.size - 1}")
            }
        }
        
        if (toDelete.isNotEmpty()) {
            println("[UserRoleMenuActionService] cleanupAllDuplicates: Found ${toDelete.size} duplicate record(s) to delete")
            userRoleMenuActionRepository.deleteAll(toDelete)
            println("[UserRoleMenuActionService] cleanupAllDuplicates: Successfully deleted ${toDelete.size} duplicate record(s)")
        } else {
            println("[UserRoleMenuActionService] cleanupAllDuplicates: No duplicate records found")
        }
    }

    @Transactional
    fun syncUserRoleMenuActions() {
        println("[UserRoleMenuActionService] syncUserRoleMenuActions: Starting sync...")
        
        // 0️⃣ Cleanup duplicate trước khi sync (chỉ cleanup 1 lần để tránh overhead)
        // Có thể comment lại sau khi đã cleanup xong
        // cleanupAllDuplicates()
        
        // 1️⃣ Lấy dữ liệu gốc từ các bảng
        val userRoles = userRoleRepository.findAll()
        val rolePermissions = rolePermissionRepository.findAll()
        val roleMenuActions = roleMenuActionRepository.findAll() // ✅ Lấy RoleMenuAction để tính baseline
        val permissions = permissionRepository.findAllActive().associateBy { it.id }
        val resources = resourceRepository.findByIsActiveTrue().associateBy { it.id }
        val menus =
            menuRepository.findByIsActiveTrueAndIsDeletedFalse().groupBy { it.resourceId } // resourceId → list<Menu>

        println("[UserRoleMenuActionService] syncUserRoleMenuActions: Loaded ${userRoles.size} userRole(s), ${rolePermissions.size} rolePermission(s), ${roleMenuActions.size} roleMenuAction(s), ${permissions.size} permission(s), ${resources.size} resource(s), ${menus.values.sumOf { it.size }} menu(s)")

        // 2️⃣ Group baseline keys theo siteId để sync riêng từng site
        val baselineBySite = mutableMapOf<UUID, MutableSet<UserRoleMenuActionKey>>()

        // 3️⃣ Sinh baseline (tập quyền nên có) từ 2 nguồn:
        //    a) RoleMenuAction (nếu có - từ saveRoleMenuAction)
        //    b) RolePermission → Permission → Resource → Menu (nếu không có RoleMenuAction)
        // ✅ FIX: Xét siteId trong key để sync đúng theo từng site
        userRoles.forEach userLoop@{ ur ->
            // ✅ Chỉ sync cho user roles có siteId
            val siteId = ur.siteId ?: return@userLoop
            
            val baselineKeys = baselineBySite.getOrPut(siteId) { mutableSetOf() }
            
            // 3a) Lấy từ RoleMenuAction trực tiếp (ưu tiên - nếu có)
            val roleMenuActionsForRole = roleMenuActions.filter { it.roleId == ur.roleId }
            if (roleMenuActionsForRole.isNotEmpty()) {
                // Có RoleMenuAction → dùng trực tiếp
                roleMenuActionsForRole.forEach { rma ->
                    baselineKeys.add(
                        UserRoleMenuActionKey(
                            userId = ur.userId!!,
                            siteId = siteId,
                            roleId = ur.roleId!!,
                            menuId = rma.menuId,
                            actionId = rma.actionId
                        )
                    )
                }
            } else {
                // 3b) Không có RoleMenuAction → tính từ RolePermission → Permission → Resource → Menu
                val rolePerms = rolePermissions.filter { it.id.roleId == ur.roleId }

                rolePerms.forEach rolePermissionLoop@{ rp ->
                    val perm = permissions[rp.id.permissionId] ?: return@rolePermissionLoop
                    val res = resources[perm.resourceId] ?: return@rolePermissionLoop
                    val relatedMenus = menus[res.id] ?: return@rolePermissionLoop

                    relatedMenus.forEach { menu ->
                        baselineKeys.add(
                            UserRoleMenuActionKey(
                                userId = ur.userId!!,
                                siteId = siteId,  // ✅ ADD siteId
                                roleId = ur.roleId!!,
                                menuId = menu.id!!,
                                actionId = perm.actionId!!
                            )
                        )
                    }
                }
            }
        }

        println("[UserRoleMenuActionService] syncUserRoleMenuActions: Generated baseline for ${baselineBySite.size} site(s): ${baselineBySite.mapValues { it.value.size }}")

        // 4️⃣ Sync từng site riêng biệt
        baselineBySite.forEach { (siteId, baselineKeys) ->
            println("[UserRoleMenuActionService] syncUserRoleMenuActions: Syncing siteId=$siteId with ${baselineKeys.size} baseline key(s)")
            syncForSite(siteId, baselineKeys)
        }
        
        println("[UserRoleMenuActionService] syncUserRoleMenuActions: Sync completed")
    }

    /**
     * Sync permissions cho một site cụ thể
     * ✅ Đảm bảo không ghi đè custom permissions (isCustom=true)
     * ✅ Tránh tạo duplicate records
     */
    private fun syncForSite(siteId: UUID, baselineKeys: Set<UserRoleMenuActionKey>) {
        println("[UserRoleMenuActionService] syncForSite: Starting sync for siteId=$siteId with ${baselineKeys.size} baseline key(s)")
        
        // 5️⃣ Lấy dữ liệu hiện tại trong DB cho site này
        // ✅ Tối ưu: Query trực tiếp từ DB với join UserRole
        val existingForSite = userRoleMenuActionRepository.findBySiteId(siteId)
            .groupBy { 
                UserRoleMenuActionKey(
                    userId = it.userId,
                    siteId = siteId,  // Use siteId from baseline
                    roleId = it.roleId,
                    menuId = it.menuId,
                    actionId = it.actionId
                )
            }
        
        println("[UserRoleMenuActionService] syncForSite: Found ${existingForSite.size} existing key(s) in DB for siteId=$siteId")
        
        // ✅ Cleanup: Xóa duplicate records (giữ lại 1 record cho mỗi key)
        // Xử lý cả custom và non-custom entries
        val toDelete = mutableListOf<UserRoleMenuAction>()
        existingForSite.forEach { (key, entries) ->
            if (entries.size > 1) {
                // Có nhiều hơn 1 entry cho cùng key → giữ lại 1 entry
                // Ưu tiên: custom active > custom inactive > non-custom active > non-custom inactive
                val customActive = entries.filter { it.isCustom && it.isActive }
                val customInactive = entries.filter { it.isCustom && !it.isActive }
                val nonCustomActive = entries.filter { !it.isCustom && it.isActive }
                val nonCustomInactive = entries.filter { !it.isCustom && !it.isActive }
                
                val toKeep = when {
                    customActive.isNotEmpty() -> customActive.first()
                    customInactive.isNotEmpty() -> customInactive.first()
                    nonCustomActive.isNotEmpty() -> nonCustomActive.first()
                    nonCustomInactive.isNotEmpty() -> nonCustomInactive.first()
                    else -> entries.first() // Fallback
                }
                
                // Xóa tất cả entries còn lại (cả custom và non-custom)
                entries.filter { it.id != toKeep.id }.forEach { toDelete.add(it) }
                
                if (entries.size > 1) {
                    println("[UserRoleMenuActionService] syncForSite: Found ${entries.size} duplicate entries for key: userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}. Keeping 1, deleting ${entries.size - 1}")
                }
            }
        }
        
        // Reload existing data sau khi cleanup (nếu có) để đảm bảo dữ liệu chính xác
        val finalExistingForSite = if (toDelete.isNotEmpty()) {
            println("[UserRoleMenuActionService] syncForSite: Cleaning up ${toDelete.size} duplicate record(s) for siteId=$siteId")
            userRoleMenuActionRepository.deleteAll(toDelete)
            // Reload sau khi cleanup
            userRoleMenuActionRepository.findBySiteId(siteId)
                .groupBy { 
                    UserRoleMenuActionKey(
                        userId = it.userId,
                        siteId = siteId,
                        roleId = it.roleId,
                        menuId = it.menuId,
                        actionId = it.actionId
                    )
                }
        } else {
            existingForSite
        }

        val toInsert = mutableListOf<UserRoleMenuAction>()
        val toUpdate = mutableListOf<UserRoleMenuAction>()

        // 6️⃣ Thêm mới hoặc bật lại các quyền có trong baseline
        var addedCount = 0
        var skippedCount = 0
        var reactivatedCount = 0
        
        baselineKeys.forEach { key ->
            val existingEntries = finalExistingForSite[key] ?: emptyList()
            
            // ✅ Ưu tiên custom permissions: chỉ tìm non-custom entries
            val nonCustomEntries = existingEntries.filter { !it.isCustom }
            val customEntries = existingEntries.filter { it.isCustom }
            val activeEntry = nonCustomEntries.find { it.isActive }
            val inactiveEntry = nonCustomEntries.find { !it.isActive }

            if (activeEntry == null) {
                // ❗Chưa có quyền active này (non-custom)
                // ✅ Chỉ thêm default permission nếu chưa có custom permission cho key này
                // Nếu có custom permission → giữ nguyên custom, không thêm default
                val hasCustom = customEntries.any { it.isActive }
                if (!hasCustom) {
                    // Nếu có inactive entry, update thay vì insert để tránh duplicate
                    if (inactiveEntry != null) {
                        inactiveEntry.isActive = true
                        toUpdate.add(inactiveEntry)
                        reactivatedCount++
                        println("[UserRoleMenuActionService] syncForSite: Reactivating existing inactive entry for key: userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}")
                    } else {
                        // Chưa có entry nào, thêm mới default permission
                        // Double-check để đảm bảo không có duplicate (có thể xảy ra nếu có race condition)
                        val alreadyExists = finalExistingForSite[key]?.any { 
                            !it.isCustom && it.isActive 
                        } == true
                        
                        if (!alreadyExists) {
                            toInsert.add(
                                UserRoleMenuAction(
                                    userId = key.userId,
                                    roleId = key.roleId,
                                    menuId = key.menuId,
                                    actionId = key.actionId,
                                    isActive = true,
                                    isCustom = false
                                )
                            )
                            addedCount++
                            println("[UserRoleMenuActionService] syncForSite: ✅ Adding new default permission for key: userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}")
                        } else {
                            skippedCount++
                            println("[UserRoleMenuActionService] syncForSite: Skipping insert - entry already exists for key: userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}")
                        }
                    }
                } else {
                    println("[UserRoleMenuActionService] syncForSite: Skipping default permission - custom permission exists for key: userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}")
                }
            } else {
                // ✅ Đã có quyền active (non-custom), không cần làm gì
                // Nhưng vẫn cần bật lại các inactive entries khác (nếu có) để đảm bảo consistency
                nonCustomEntries
                    .filter { !it.isActive && it.id != activeEntry.id }
                    .forEach {
                        it.isActive = true
                        toUpdate.add(it)
                        println("[UserRoleMenuActionService] syncForSite: Reactivating duplicate inactive entry for key: userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}")
                    }
            }
        }

        // 7️⃣ Vô hiệu hóa quyền không còn tồn tại trong baseline
        // Logic:
        // 1. Non-custom permissions: Disable khi không có role nào có permission đó (không có trong baseline)
        // 2. Custom permissions: Giữ nguyên (chỉ bị bỏ khi user tự bỏ qua saveCustomUserPermissions)
        finalExistingForSite.forEach { (key, entries) ->
            if (!baselineKeys.contains(key)) {
                // Chỉ disable non-custom permissions
                // Custom permissions giữ nguyên (chỉ bị bỏ khi user tự bỏ)
                val toDisable = entries.filter { it.isActive && !it.isCustom }
                if (toDisable.isNotEmpty()) {
                    toDisable.forEach {
                        it.isActive = false
                        toUpdate.add(it)
                        println("[UserRoleMenuActionService] syncForSite: Disabling non-custom permission (no role has this permission): userId=${key.userId}, roleId=${key.roleId}, menuId=${key.menuId}, actionId=${key.actionId}")
                    }
                }
            }
        }

        // 8️⃣ Lưu thay đổi vào DB
        if (toInsert.isNotEmpty()) {
            userRoleMenuActionRepository.saveAll(toInsert)
            println("[UserRoleMenuActionService] syncForSite: ✅ Inserted ${toInsert.size} new permission(s) for siteId=$siteId")
        }
        if (toUpdate.isNotEmpty()) {
            userRoleMenuActionRepository.saveAll(toUpdate)
            println("[UserRoleMenuActionService] syncForSite: ✅ Updated ${toUpdate.size} permission(s) for siteId=$siteId")
        }
        
        println("[UserRoleMenuActionService] syncForSite: Summary for siteId=$siteId - Added: $addedCount, Reactivated: $reactivatedCount, Skipped: $skippedCount")
    }

    // helper key để so sánh - ✅ ADD siteId
    data class UserRoleMenuActionKey(
        val userId: UUID,
        val siteId: UUID,  // ✅ ADD
        val roleId: UUID,
        val menuId: UUID,
        val actionId: UUID
    )

    @Transactional
    fun deletePermissionFromRole(roleId: UUID) {
        val delete = userRoleMenuActionRepository.findByRoleIdAndIsCustomFalseAndIsActiveTrue(roleId)
        if(delete.isNotEmpty()) {
            userRoleMenuActionRepository.deleteAll(delete)
        }
    }

}