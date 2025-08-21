package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.response.UserDTO
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, UUID> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.UserDTO(u, e)
        FROM User u
            LEFT JOIN Employee e ON e.id = u.employeeId AND e.isDeleted = false AND e.isActive = true 
        WHERE CAST(FUNCTION('unaccent', u.userTitle) AS STRING) ILIKE CAST(FUNCTION('unaccent', :userTitle) AS STRING) 
            AND ((u.employeeId IS NULL AND :employeeName = '%') 
                OR CAST(FUNCTION('unaccent', e.fullName) AS STRING) ILIKE CAST(FUNCTION('unaccent', :employeeName) AS STRING))
            AND (:status IS NULL OR STR(u.status) = :status) 
            AND STR(u.status) <> :deletedStatus
    """
    )
    fun search(
        userTitle: String,
        employeeName: String,
        status: String?,
        pageable: Pageable,
        deletedStatus: String = UserStatus.DELETED.name
    ): Page<UserDTO>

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