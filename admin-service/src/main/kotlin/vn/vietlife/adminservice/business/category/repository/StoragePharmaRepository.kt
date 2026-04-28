package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStoragePharmaRequest
import vn.vietlife.adminservice.business.category.dto.response.StoragePharmaResponse
import vn.vietlife.adminservice.business.category.entity.StoragePharma
import java.util.*

interface StoragePharmaRepository:JpaRepository<StoragePharma, UUID> {
    @Query("""
        select new vn.vietlife.adminservice.business.category.dto.response.StoragePharmaResponse(sp,p,pt)
        from StoragePharma sp
            left join Pharma p on sp.pharmaId = p.id and p.isDeleted = false
            left join PharmaType pt on sp.pharmaTypeId = pt.id and pt.isDeleted = false
        where sp.siteId = :#{#search.siteId} and sp.storageId = :#{#search.storageId}
        and (coalesce(:#{#search.pharmaTypeId},null) is null or sp.pharmaTypeId = :#{#search.pharmaTypeId}) 
        and (coalesce(:#{#search.keyword},null) is null or lower(function('unaccent',p.name) ) like concat('%',lower(function('unaccent',:#{#search.keyword})),'%')) 
    """)
    fun search(search: SearchStoragePharmaRequest, pageable: Pageable): Page<StoragePharmaResponse>

    @Query(
        """
               select exists(
            select 1 
            from StoragePharma sp
                left join Pharma p on sp.pharmaId = p.id and p.isDeleted = false and p.isActive = true
            where sp.storageId = :storageId
            and p.pharmaType not in :pharmaTypes and p.id is not null
        )
    """
    )
    fun existsByStorageIdAndPharmaTypesNot(storageId: UUID, pharmaTypes: List<UUID>): Boolean
    fun findByStorageIdAndSiteId(storageId: UUID, siteId: UUID): MutableList<StoragePharma>
}