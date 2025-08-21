package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import java.util.*

@Repository
interface UserRoleMenuActionRepository : JpaRepository<UserRoleMenuAction, UUID> {
    fun findByUserId(userId: UUID): List<UserRoleMenuAction>
    fun findByUserIdAndRoleId(userId: UUID, roleId: UUID): List<UserRoleMenuAction>

    fun findByUserIdAndMenuId(userId: UUID, menuId: UUID): List<UserRoleMenuAction>


}
