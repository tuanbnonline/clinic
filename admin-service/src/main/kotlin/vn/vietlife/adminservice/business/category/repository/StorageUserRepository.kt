package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageUserRequest
import vn.vietlife.adminservice.business.category.dto.response.StorageUserProjection
import vn.vietlife.adminservice.business.category.dto.response.UserStorageResponse
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.core.constant.admin.StorageRole
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

interface StorageUserRepository : JpaRepository<StorageUser, UUID> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): StorageUser?

    fun findAllByIdInAndIsActiveAndIsDeleted(
        id: Collection<UUID>, isActive: Boolean = true, isDeleted: Boolean = false,
    ): MutableList<StorageUser>

    fun findAllByStorageId(storageId: UUID): MutableList<StorageUser>

    @Query(
        """
        select 
            su.id as id,
            su.storage_id as storageId,
            s.name as storageName,
            su.user_id as userId,
            u.user_title as userName,
            e.full_name as employeeName,
            e.id as employeeId,
            su.storage_role as storageRole,
            su.is_active as isActive,
            su.is_deleted as isDeleted
        from system.sys_storage_user su
            join system.sys_storage s on su.storage_id = s.id and s.is_active = true and s.is_deleted = false
            join system.sys_user u on su.user_id = u.id and u.status= cast(:userStatus as system.user_status)
            left join system.sys_employee e on e.id = u.employee_id and e.is_active = true and e.is_deleted = false
        where su.is_active = true and su.is_deleted = false
        and (coalesce(:#{#search.storageId},null) is null or su.storage_id = :#{#search.storageId})
        and (coalesce(:#{#search.userId},null) is null or su.user_id = :#{#search.userId})
        and (coalesce(:#{#search.siteId},null) is null or s.site_id = :#{#search.siteId})
        
    """, nativeQuery = true
    )
    fun search(
        search: SearchStorageUserRequest,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name,
    ): Page<StorageUserProjection>

    @Query(
        """
        select 
            su.id as id,
            su.storage_id as storageId,
            s.name as storageName,
            su.user_id as userId,
            u.user_title as userName,
            e.full_name as employeeName,
            e.id as employeeId,
            su.storage_role as storageRole,
            su.is_active as isActive,
            su.is_deleted as isDeleted,
            COALESCE(array_remove(array_agg(s_parent.storage_parent_id), NULL), '{}') AS parentIds
        from system.sys_storage_user su
            join system.sys_storage s on su.storage_id = s.id and s.is_active = true and s.is_deleted = false
            join system.sys_user u on su.user_id = u.id and u.status= cast(:userStatus as system.user_status)
            left join system.sys_employee e on e.id = u.employee_id and e.is_active = true and e.is_deleted = false
            left join system.sys_storage_parent s_parent on s.id = s_parent.storage_child_id
        where su.is_active = true and su.is_deleted = false
        and (coalesce(:#{#search.storageId},null) is null or su.storage_id = :#{#search.storageId})
        and (coalesce(:#{#search.userId},null) is null or su.user_id = :#{#search.userId})
        and (coalesce(:#{#search.siteId},null) is null or s.site_id = :#{#search.siteId})
        group by s.id,su.id,u.id,e.id
    """, nativeQuery = true
    )
    fun searchWithParentIds(
        search: SearchStorageUserRequest,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name,
    ): Page<StorageUserProjection>


    fun existsByUserIdAndStorageIdAndIsActiveAndIsDeleted(
        userId: UUID,
        storageId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): Boolean

    fun existsByStorageIdAndStorageRoleAndIsActiveAndIsDeleted(
        storageId: UUID,
        storageRole: StorageRole,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): Boolean

    @Query("""
        SELECT new vn.vietlife.adminservice.business.category.dto.response.UserStorageResponse(s.siteId, u.id, s.id) 
        FROM StorageUser su
            JOIN Storage s ON su.storageId = s.id
            JOIN User u ON su.userId = u.id
        WHERE u.id = :userId AND u.status = :userStatus AND su.isActive = TRUE AND su.isDeleted = FALSE
    """)
    fun findByUserId(userId: UUID, userStatus: UserStatus = UserStatus.ACTIVE): List<UserStorageResponse>

    @Query("""
        SELECT su 
        FROM StorageUser su
            JOIN Storage s ON su.storageId = s.id AND s.isActive = TRUE AND s.isDeleted = FALSE 
            JOIN User u ON su.userId = u.id
        WHERE u.id = :userId AND s.siteId = :siteId AND su.isActive = TRUE AND su.isDeleted = FALSE
    """)
    fun findByUserIdAndSiteId(userId: UUID, siteId: UUID): List<StorageUser>

    @Modifying
    @Query("""
        UPDATE StorageUser su
        SET su.isDeleted = true, su.isActive = false
        WHERE su.userId = :userId
        AND EXISTS (
            SELECT 1 FROM Storage s
            WHERE s.id = su.storageId
              AND s.siteId = :siteId
        )
    """)
    fun deleteByUserIdAndSiteId(userId: UUID, siteId: UUID)
}