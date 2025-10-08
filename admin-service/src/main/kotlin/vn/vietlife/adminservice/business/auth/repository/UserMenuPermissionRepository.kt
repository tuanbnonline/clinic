package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.auth.entity.UserMenuPermission
import vn.vietlife.adminservice.business.auth.entity.id.UserMenuPermissionId
import vn.vietlife.adminservice.business.category.dto.response.MenuDTO
import java.util.*

interface UserMenuPermissionRepository : JpaRepository<UserMenuPermission, UserMenuPermissionId> {
    @Query(
        """
        SELECT DISTINCT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, mg, pm, p) FROM UserMenuPermission ump
            LEFT JOIN Menu m ON ump.id.menuId = m.id AND m.isDeleted = false AND m.isActive = true
            LEFT JOIN MenuGroup mg ON m.menuGroupId = mg.id AND mg.isDeleted = false AND mg.isActive = true 
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true 
            LEFT JOIN Permission p ON m.permissionId = p.id AND p.isDeleted = false AND p.isActive = true 
        WHERE ump.id.siteId = :siteId AND ump.id.userId = :userId
    """
    )
    fun findBySiteIdAndUserId(siteId: UUID, userId: UUID): List<MenuDTO>

    @Query(
        """
        SELECT DISTINCT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, mg, pm, null) 
        FROM Menu m
            LEFT JOIN MenuGroup mg ON m.menuGroupId = mg.id AND mg.isDeleted = false AND mg.isActive = true 
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true
        WHERE m.isDeleted = false AND m.isActive = true
    """
    )
    fun findAdminMenus(): List<MenuDTO>
}