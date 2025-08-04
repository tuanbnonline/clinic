package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction

@Repository
interface RoleMenuActionRepository : JpaRepository<RoleMenuAction, Long> {
    fun findByRoleId(roleId: Long): List<RoleMenuAction>
}
