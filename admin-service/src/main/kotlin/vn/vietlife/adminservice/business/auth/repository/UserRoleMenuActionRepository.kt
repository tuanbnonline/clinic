package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.dto.response.CopyUserRoleMenuActionResponse
import vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import java.util.*

@Repository
interface UserRoleMenuActionRepository : JpaRepository<UserRoleMenuAction, UUID> {
    @Query("""
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
        WHERE urma.userId = :userId AND urma.isActive = TRUE 
    """)
    fun findByUserId(userId: UUID): List<UserRoleMenuActionResponse>
    
    @Query("""
        SELECT DISTINCT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
            INNER JOIN UserRole ur
                ON ur.userId = urma.userId
                AND ur.roleId = urma.roleId
        WHERE urma.userId = :userId
            AND ur.siteId = :siteId
            AND urma.isActive = TRUE
    """)
    fun findByUserIdAndSiteId(userId: UUID, siteId: UUID): List<UserRoleMenuActionResponse>
    fun findByUserIdAndRoleIdAndIsCustomFalse(userId: UUID, roleId: UUID): List<UserRoleMenuAction>

    @Query("""
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
        WHERE urma.userId = :userId AND urma.menuId = :menuId AND urma.isActive = TRUE 
    """)
    fun findByUserIdAndMenuId(userId: UUID, menuId: UUID): List<UserRoleMenuActionResponse>
    
    @Query("""
        SELECT DISTINCT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
            INNER JOIN UserRole ur
                ON ur.userId = urma.userId
                AND ur.roleId = urma.roleId
        WHERE urma.userId = :userId
            AND urma.menuId = :menuId
            AND ur.siteId = :siteId
            AND urma.isActive = TRUE
    """)
    fun findByUserIdAndMenuIdAndSiteId(userId: UUID, menuId: UUID, siteId: UUID): List<UserRoleMenuActionResponse>

    /**
     * Tìm tất cả UserRoleMenuAction cho một site cụ thể
     * ✅ Tối ưu: Join với UserRole để filter theo siteId ngay từ DB
     */
    @Query("""
        SELECT urma
        FROM UserRoleMenuAction urma
        INNER JOIN UserRole ur 
            ON ur.userId = urma.userId 
            AND ur.roleId = urma.roleId
        WHERE ur.siteId = :siteId
    """)
    fun findBySiteId(siteId: UUID): List<UserRoleMenuAction>

    /**
     * Tìm tất cả UserRoleMenuAction cho một resource cụ thể
     * ✅ Resource-based: Join với Menu để filter theo resourceId
     * ✅ Tối ưu: Join với UserRole để filter theo siteId ngay từ DB
     */
    @Query("""
        SELECT DISTINCT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
            INNER JOIN Menu m ON urma.menuId = m.id
            INNER JOIN UserRole ur 
                ON ur.userId = urma.userId 
                AND ur.roleId = urma.roleId
        WHERE m.resourceId = :resourceId 
            AND urma.userId = :userId
            AND urma.isActive = TRUE
        ORDER BY urma.actionId, urma.isCustom DESC
    """)
    fun findByUserIdAndResourceId(userId: UUID, resourceId: UUID): List<UserRoleMenuActionResponse>
    
    @Query("""
        SELECT DISTINCT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
            INNER JOIN Menu m ON urma.menuId = m.id
            INNER JOIN UserRole ur 
                ON ur.userId = urma.userId 
                AND ur.roleId = urma.roleId
        WHERE m.resourceId = :resourceId 
            AND urma.userId = :userId
            AND ur.siteId = :siteId
            AND urma.isActive = TRUE
        ORDER BY urma.actionId, urma.isCustom DESC
    """)
    fun findByUserIdAndResourceIdAndSiteId(userId: UUID, resourceId: UUID, siteId: UUID): List<UserRoleMenuActionResponse>

    fun findByRoleIdAndIsCustomFalseAndIsActiveTrue(roleId: UUID): List<UserRoleMenuAction>

    @Query("""
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.CopyUserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
        WHERE urma.userId = :userId AND urma.isActive = TRUE 
    """)
    fun findAllByUserId(userId: UUID): List<CopyUserRoleMenuActionResponse>


    @Query("""
        SELECT urma
        FROM UserRoleMenuAction urma
        WHERE urma.userId = :userId
        AND urma.isActive = true
    """)
    fun findUserRoleMenuActionByUserId(@Param("userId") userId: UUID): List<UserRoleMenuAction>

}
