package vn.vietlife.authservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.authservice.entity.User
import vn.vietlife.authservice.payload.response.SiteDepartmentProjection
import vn.vietlife.authservice.payload.response.StorageCategoryProjection
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

interface UserRepository : JpaRepository<User, UUID> {
    fun existsByIdAndStatus(userId: UUID, status: UserStatus = UserStatus.ACTIVE): Boolean

    fun findByIdAndStatus(id: UUID, status: UserStatus = UserStatus.ACTIVE): User?

    @Query(
        """
        SELECT DISTINCT s.id        AS siteId,
               s.code      AS siteCode,
               s.name      AS siteName,
               d.id        AS departmentId,
               d.code      AS departmentCode,
               d.name      AS departmentName,
               d.parent_id AS departmentParentId,
               d.site_id   AS departmentSiteId
        FROM system.sys_user_dept ud
                 JOIN system.sys_department d ON ud.dept_id = d.id AND d.is_active = true AND d.is_deleted = false
                 JOIN system.sys_site s ON ud.site_id = s.id AND d.site_id = s.id AND s.is_active = true AND s.is_deleted = false
                 JOIN system.sys_user u ON ud.user_id = u.id AND u.status = CAST(:status AS system.user_status)
        WHERE ud.user_id = :userId
    """, nativeQuery = true
    )
    fun findUserSiteDepartment(userId: UUID, status: String = UserStatus.ACTIVE.name): List<SiteDepartmentProjection>

    @Query("""
        SELECT s.id, s.code, s.name, s.site_id
        FROM system.sys_storage s
                 JOIN system.sys_storage_user su ON s.id = su.storage_id AND su.is_deleted = FALSE AND su.is_active = TRUE
        WHERE su.user_id = :userId
          AND s.is_deleted = FALSE
          AND s.is_active = TRUE
    """, nativeQuery = true)
    fun findUserStorages(userId: UUID): List<StorageCategoryProjection>
}