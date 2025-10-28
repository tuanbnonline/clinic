package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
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
    fun findByUserIdAndRoleIdAndIsCustomFalse(userId: UUID, roleId: UUID): List<UserRoleMenuAction>

    @Query("""
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.UserRoleMenuActionResponse(urma, a)
        FROM UserRoleMenuAction urma
            LEFT JOIN Action a ON urma.actionId = a.id
        WHERE urma.userId = :userId AND urma.menuId = :menuId AND urma.isActive = TRUE 
    """)
    fun findByUserIdAndMenuId(userId: UUID, menuId: UUID): List<UserRoleMenuActionResponse>


}
