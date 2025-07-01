package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageNormRequest
import vn.vietlife.adminservice.business.category.dto.response.StorageNormResponse
import vn.vietlife.adminservice.business.category.entity.StorageNorm

interface StorageNormRepository : JpaRepository<StorageNorm, Long> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: Long,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): StorageNorm?

    fun findAllByIdInAndIsActiveAndIsDeleted(
        id: Collection<Long>, isActive: Boolean = true, isDeleted: Boolean = false
    ): MutableList<StorageNorm>

    fun findAllByStorageId(storageId: Long): MutableList<StorageNorm>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.StorageNormResponse(sn,s,p)
        from StorageNorm sn
            left join Storage s on sn.storageId = s.id and s.isActive = true and s.isDeleted = false
             left join Pharma p on sn.pharmaId = p.id and p.isActive = true and p.isDeleted = false
        where sn.isActive = true and sn.isDeleted = false
        and (coalesce(:#{#search.storageId},null) is null or sn.storageId = :#{#search.storageId})
    """
    )
    fun search(search: SearchStorageNormRequest, pageable: Pageable): Page<StorageNormResponse>
    fun existsByPharmaIdAndStorageIdAndIsActive(pharmaId: Long, storageId: Long, isActive: Boolean = true): Boolean
}