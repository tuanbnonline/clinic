package vn.vietlife.pharmaservice.business.pharmaStandard.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.SearchStoragePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.StoragePharmaStandardProjection
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.StoragePharmaStandard
import java.util.*

interface StoragePharmaStandardRepository : JpaRepository<StoragePharmaStandard, UUID> {

    @Query(
        """
        select sps.*, s.name as storageName
        from hms.storage_pharma_standard sps  
            left join system.sys_storage s on sps.storage_id = s.id and s.is_deleted = false and s.is_active = true
        where sps.is_deleted = false 
        and (coalesce(:#{#search.storageId},null) is null or sps.storage_id = :#{#search.storageId} )
        and (coalesce(:#{#search.name},null) is null or sps.name = :#{#search.name} )
        and (coalesce(:#{#search.id},null) is null or sps.id = :#{#search.id} )
        and (coalesce(:#{#search.keyword},null) is null or unaccent(sps.name) ilike concat('%',unaccent(:#{#search.keyword}),'%')
                or unaccent(sps.code) ilike concat('%',unaccent(:#{#search.keyword}),'%')
         )
    """, nativeQuery = true
    )
    fun search(search: SearchStoragePharmaStandardRequest, pageable: Pageable): Page<StoragePharmaStandardProjection>
    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): StoragePharmaStandard?
}