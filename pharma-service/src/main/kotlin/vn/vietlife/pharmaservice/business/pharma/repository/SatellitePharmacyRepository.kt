package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy.PendingSatellitePharmacySearch
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PendingSatellitePharmacy
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

interface SatellitePharmacyRepository : JpaRepository<StockDocument, UUID> {

    @Query(
        """
        with otherSite as (
            select ss2.id
            from system.sys_site ss 
            join system.sys_site ss2 on ss.province_id = ss2.province_id
            where ss.is_deleted = false and ss.is_active = true
            and ss.id = :#{#search.siteId}
        )
        
        
        select ep.id
        from hms.exam_prescription ep
        left join hms.exam e on ep.exam_id = e.id and e.is_active = true and e.is_deleted = false
        left join otherSite s on s.id = e.site_id
        where ep.is_active = true and ep.is_deleted = false
        
        
        union 
        
        select psd.id 
        from hms.pharma_stock_document psd
        where psd.is_active = true and psd.is_deleted = false
        
        
    """, nativeQuery = true
    )
    fun getPendingSatellitePharmacy(
        search: PendingSatellitePharmacySearch,
        pageable: Pageable
    ): Page<PendingSatellitePharmacy>
}