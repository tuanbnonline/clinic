package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.response.UserProjection
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, UUID> {

//    @Query(
//        """
//        SELECT new vn.vietlife.adminservice.business.category.dto.response.UserDTO(
//            u, e
//        )
//        FROM User u
//            LEFT JOIN Employee e ON e.id = u.employeeId AND e.isDeleted = false AND e.isActive = true
//        WHERE unaccent(u.userTitle) ILIKE unaccent(:userTitle)
//            AND (:employeeName = '%' OR (u.employeeId IS NOT NULL AND unaccent(e.fullName) ILIKE unaccent(:employeeName)))
//            AND (:status IS NULL OR STR(u.status) = :status)
//            AND STR(u.status) <> :deletedStatus
//    """
//    )
    @Query("""
        SELECT u.id         AS id,
               u.user_type  AS userType,
               e.id         AS employeeId,
               u.user_title AS userTitle,
               uc.username  AS username,
               u.avatar     AS avatar,
               u.status     AS status,
               u.locale     AS locale,
               e.full_name  AS employeeName,
               site.name    AS siteName
        FROM system.sys_user u
                 LEFT JOIN system.sys_user_credential uc ON u.id = uc.user_id
                 LEFT JOIN system.sys_employee e ON u.employee_id = e.id AND e.is_deleted = FALSE AND e.is_active = TRUE
                 LEFT JOIN system.sys_site site ON site.id = e.site_id AND site.is_deleted = FALSE AND site.is_active = TRUE
        WHERE unaccent(u.user_title) ILIKE unaccent(:userTitle)
            AND unaccent(uc.username) ILIKE unaccent(:username)
            AND (:employeeName = '%' OR (u.employee_id IS NOT NULL AND unaccent(e.full_name) ILIKE unaccent(:employeeName)))
            AND (:status IS NULL OR u.status = CAST(:status AS system.user_status))
            AND u.status <> CAST(:deletedStatus AS system.user_status)
            AND (:siteId IS NULL OR site.id = :siteId)
            AND (
                :isSystemAdmin = true
                OR EXISTS (
                    SELECT 1
                    FROM system.sys_user_dept sys_user_dept
                    JOIN system.sys_user_dept sys_user_dept_current
                        ON sys_user_dept.site_id = sys_user_dept_current.site_id
                    WHERE sys_user_dept.user_id = u.id
                      AND sys_user_dept_current.user_id = :userId
                )
            )
    """, countQuery = """
                SELECT COUNT(1)
        FROM system.sys_user u
                 LEFT JOIN system.sys_user_credential uc ON u.id = uc.user_id
                 LEFT JOIN system.sys_employee e ON u.employee_id = e.id AND e.is_deleted = FALSE AND e.is_active = TRUE
                 LEFT JOIN system.sys_site site ON site.id = e.site_id AND site.is_deleted = FALSE AND site.is_active = TRUE
        WHERE unaccent(u.user_title) ILIKE unaccent(:userTitle)
            AND unaccent(uc.username) ILIKE unaccent(:username)
            AND (:employeeName = '%' OR (u.employee_id IS NOT NULL AND unaccent(e.full_name) ILIKE unaccent(:employeeName)))
            AND (:status IS NULL OR u.status = CAST(:status AS system.user_status))
            AND u.status <> CAST(:deletedStatus AS system.user_status)
            AND (:siteId IS NULL OR site.id = :siteId)
            AND (
                :isSystemAdmin = true
                OR EXISTS (
                    SELECT 1
                    FROM system.sys_user_dept sys_user_dept
                    JOIN system.sys_user_dept sys_user_dept_current
                        ON sys_user_dept.site_id = sys_user_dept_current.site_id
                    WHERE sys_user_dept.user_id = u.id
                      AND sys_user_dept_current.user_id = :userId
                )
            )
    """, nativeQuery = true)
    fun search(
        userTitle: String,
        username: String,
        employeeName: String,
        status: String?,
        siteId: UUID?,
        userId: UUID?,
        isSystemAdmin: Boolean? = false,
        deletedStatus: String,
        pageable: Pageable
): Page<UserProjection>

    fun existsByEmployeeIdAndStatusNot(employeeId: UUID, status: UserStatus = UserStatus.DELETED): Boolean

    fun findByStatus(status: UserStatus? = UserStatus.ACTIVE): List<User>

    @Query(
        """
        SELECT u FROM User u
        JOIN UserRole ur ON u.id = ur.userId
        WHERE ur.roleId = :roleId AND ur.siteId = :siteId
    """
    )
    fun findByRole(roleId: UUID, siteId: UUID): List<User>
}