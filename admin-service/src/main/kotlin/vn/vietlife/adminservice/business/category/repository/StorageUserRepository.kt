package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageUserRequest
import vn.vietlife.adminservice.business.category.dto.response.StorageUserResponse
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.adminservice.constant.StorageRole

interface StorageUserRepository : JpaRepository<StorageUser, Long> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: Long,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): StorageUser?

    fun findAllByIdInAndIsActiveAndIsDeleted(
        id: Collection<Long>, isActive: Boolean = true, isDeleted: Boolean = false
    ): MutableList<StorageUser>

    fun findAllByStorageId(storageId: Long): MutableList<StorageUser>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.StorageUserResponse(su,s,u)
        from StorageUser su
            left join Storage s on su.storageId = s.id and s.isActive = true and s.isDeleted = false
             left join Employee u on su.userId = u.id and u.isActive = true and u.isDeleted = false
        where su.isActive = true and su.isDeleted = false
        and (coalesce(:#{#search.storageId},null) is null or su.storageId = :#{#search.storageId})
    """
    )
    fun search(search: SearchStorageUserRequest, pageable: Pageable): Page<StorageUserResponse>
    fun existsByStorageIdAndStorageRoleAndIsActive(
        storageId: Long,
        storageRole: StorageRole,
        isActive: Boolean = true
    ): Boolean

    fun existsByUserIdAndStorageIdAndIsActive(userId: Long, storageId: Long, isActive: Boolean = true): Boolean

}