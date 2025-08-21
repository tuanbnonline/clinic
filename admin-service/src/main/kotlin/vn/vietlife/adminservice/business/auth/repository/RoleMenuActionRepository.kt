package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction
import java.util.*

@Repository
interface RoleMenuActionRepository : JpaRepository<RoleMenuAction, UUID> {
    fun findByRoleId(roleId: UUID): List<RoleMenuAction>
}
