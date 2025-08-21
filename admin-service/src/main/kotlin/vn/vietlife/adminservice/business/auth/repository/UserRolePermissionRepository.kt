package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.auth.entity.UserRolePermission
import vn.vietlife.adminservice.business.auth.entity.id.UserRolePermissionId
import java.util.*

interface UserRolePermissionRepository : JpaRepository<UserRolePermission, UserRolePermissionId> {
    fun findById_SiteIdAndId_UserId(siteId: UUID, userId: UUID): List<UserRolePermission>
}