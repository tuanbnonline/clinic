package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.dto.response.RoleMenuActionResponse
import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction
import java.util.*

@Repository
interface RoleMenuActionRepository : JpaRepository<RoleMenuAction, UUID> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.RoleMenuActionResponse(rma, a)
        FROM RoleMenuAction rma 
            LEFT JOIN Action a ON rma.actionId = a.id AND a.isDeleted = FALSE AND a.isActive = TRUE 
        WHERE rma.roleId = :roleId
    """
    )
    fun findByRole(roleId: UUID): List<RoleMenuActionResponse>

    fun findByRoleId(roleId: UUID): List<RoleMenuAction>
    
    fun existsByRoleIdAndMenuIdAndActionId(roleId: UUID, menuId: UUID, actionId: UUID): Boolean
    
    fun findByRoleIdAndActionId(roleId: UUID, actionId: UUID): List<RoleMenuAction>
    
    @Modifying
    @Query("DELETE FROM RoleMenuAction rma WHERE rma.roleId = :roleId AND rma.actionId = :actionId AND rma.menuId IN :menuIds")
    fun deleteByRoleIdAndActionIdAndMenuIds(roleId: UUID, actionId: UUID, menuIds: List<UUID>)
}
