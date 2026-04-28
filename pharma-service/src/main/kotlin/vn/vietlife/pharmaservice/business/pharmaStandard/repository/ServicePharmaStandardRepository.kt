package vn.vietlife.pharmaservice.business.pharmaStandard.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.SearchServicePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.ServicePharmaStandardProjection
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.ServicePharmaStandard
import java.util.*

interface ServicePharmaStandardRepository : JpaRepository<ServicePharmaStandard, UUID> {

    @Query(
        """
        select sps.*, s.name as serviceName,sg.name as serviceGroupName
        from hms.service_pharma_standard sps  
            left join system.sys_service s on sps.service_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_service_group sg on sg.id = s.service_group_id and sg.is_deleted = false and sg.is_active = true
        where sps.is_deleted = false 
        and (coalesce(:#{#search.serviceId},null) is null or sps.service_id = :#{#search.serviceId} )
        and (coalesce(:#{#search.name},null) is null or sps.name = :#{#search.name} )
        and (coalesce(:#{#search.id},null) is null or sps.id = :#{#search.id} )
        and (coalesce(:#{#search.isActive},null) is null or sps.is_active = :#{#search.isActive} )
        and (coalesce(:#{#search.keyword},null) is null or unaccent(sps.name) ilike concat('%',unaccent(:#{#search.keyword}),'%')
                or unaccent(sps.code) ilike concat('%',unaccent(:#{#search.keyword}),'%')
         )
    """, nativeQuery = true
    )
    fun search(search: SearchServicePharmaStandardRequest, pageable: Pageable): Page<ServicePharmaStandardProjection>
    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): ServicePharmaStandard?

    @Query(
        """
        select spd.*,spdt.*,unit.name as unitName
        from hms.service_pharma_standard spd
            left join hms.service_pharma_standard_dt spdt on spd.id = spdt.service_pharma_standard_id 
            left join system.sys_category unit on spdt.unit_id = unit.id and unit.is_deleted = false
        where spd.service_id = :serviceId
        and spd.is_deleted = false
        and spdt.pharma_id = :pharmaId
    """, nativeQuery = true
    )
    fun findByServiceIdAndPharmaId(serviceId: UUID, pharmaId: UUID): ServicePharmaStandardProjection?


    @Query(
        """
        select p.code as pharmaCode,p.name as pharmaName,unit.name as unitName,spdt.quantity as quantity,p.id as pharmaId,unit.id as unitId
        from hms.service_pharma_standard spd
            left join hms.service_pharma_standard_dt spdt on spd.id = spdt.service_pharma_standard_id 
            left join system.sys_category unit on spdt.unit_id = unit.id and unit.is_deleted = false
            left join system.sys_pharma p on spdt.pharma_id = p.id and p.is_active = true 
        where spd.service_id = :serviceId
        and spd.is_deleted = false
        order by spd.created_at
    """, nativeQuery = true
    )
    fun findByServiceId(serviceId: UUID): List<ServicePharmaStandardProjection>
}