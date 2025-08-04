package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.auth.entity.UserRolePermission
import vn.vietlife.adminservice.business.auth.entity.id.UserRolePermissionId

interface UserRolePermissionRepository : JpaRepository<UserRolePermission, UserRolePermissionId> {
    fun findById_SiteIdAndId_UserId(siteId: Long, userId: Long): List<UserRolePermission>
}