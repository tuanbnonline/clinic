package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageNormRequest
import vn.vietlife.adminservice.business.category.dto.response.StorageNormResponse
import vn.vietlife.adminservice.business.category.entity.StorageNorm
import java.util.*

interface StorageNormRepository : JpaRepository<StorageNorm, UUID> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): StorageNorm?

    fun findAllByIdInAndIsActiveAndIsDeleted(
        id: Collection<UUID>, isActive: Boolean = true, isDeleted: Boolean = false
    ): MutableList<StorageNorm>

    fun findAllByStorageId(storageId: UUID): MutableList<StorageNorm>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.StorageNormResponse(sn,s,p)
        FROM StorageNorm sn
            LEFT JOIN Storage s ON sn.storageId = s.id AND s.isActive = true AND s.isDeleted = false
             LEFT JOIN Pharma p ON sn.pharmaId = p.id AND p.isActive = true AND p.isDeleted = false
        WHERE sn.isActive = true AND sn.isDeleted = false
        AND (COALESCE(:#{#search.storageId}, NULL) IS NULL OR sn.storageId = :#{#search.storageId})
    """
    )
    fun search(search: SearchStorageNormRequest, pageable: Pageable): Page<StorageNormResponse>
    fun existsByPharmaIdAndStorageIdAndIsActive(pharmaId: UUID, storageId: UUID, isActive: Boolean = true): Boolean
}