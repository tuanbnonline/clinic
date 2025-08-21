package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageUserRequest
import vn.vietlife.adminservice.business.category.dto.response.StorageUserProjection
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.adminservice.constant.StorageRole
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

interface StorageUserRepository : JpaRepository<StorageUser, UUID> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): StorageUser?

    fun findAllByIdInAndIsActiveAndIsDeleted(
        id: Collection<UUID>, isActive: Boolean = true, isDeleted: Boolean = false
    ): MutableList<StorageUser>

    fun findAllByStorageId(storageId: UUID): MutableList<StorageUser>

    @Query(
        """
        SELECT 
            su.id AS id,
            su.storage_id AS storageId,
            s.name AS storageName,
            su.user_id AS userId,
            u.user_title AS userName,
            e.full_name AS employeeName,
            e.id AS employeeId,
            su.storage_role AS storageRole,
            su.is_active AS isActive,
            su.is_deleted AS isDeleted
        FROM system.sys_storage_user su
            JOIN system.sys_storage s ON su.storage_id = s.id AND s.is_active = true AND s.is_deleted = false
            JOIN system.sys_user u ON su.user_id = u.id AND u.status= CAST(:userStatus AS system.user_status)
            LEFT JOIN system.sys_employee e ON e.id = u.employee_id AND e.is_active = true AND e.is_deleted = false
        WHERE su.is_active = true AND su.is_deleted = false
        AND (COALESCE(:#{#search.storageId}, NULL) IS NULL OR su.storage_id = :#{#search.storageId})
        AND (COALESCE(:#{#search.userId}, NULL) IS NULL OR su.user_id = :#{#search.userId})
        
    """, nativeQuery = true
    )
    fun search(
        search: SearchStorageUserRequest,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name
    ): Page<StorageUserProjection>


    fun existsByUserIdAndStorageIdAndIsActive(userId: UUID, storageId: UUID, isActive: Boolean = true): Boolean
    fun existsByStorageIdAndStorageRoleAndIsActiveAndIsDeleted(
        storageId: UUID,
        storageRole: StorageRole,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Boolean

}