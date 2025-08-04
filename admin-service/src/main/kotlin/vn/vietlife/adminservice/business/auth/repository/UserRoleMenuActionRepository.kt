package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction

@Repository
interface UserRoleMenuActionRepository : JpaRepository<UserRoleMenuAction, Long> {
    fun findByUserId(userId: Long): List<UserRoleMenuAction>
    fun findByUserIdAndRoleId(userId: Long, roleId: Long): List<UserRoleMenuAction>

    fun findByUserIdAndMenuId(userId: Long, menuId: Long): List<UserRoleMenuAction>


}
