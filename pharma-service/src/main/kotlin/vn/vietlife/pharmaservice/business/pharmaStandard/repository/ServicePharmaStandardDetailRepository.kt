package vn.vietlife.pharmaservice.business.pharmaStandard.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.ServicePharmaStandardDetailResponse
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.ServicePharmaStandardDetail
import java.util.*

interface ServicePharmaStandardDetailRepository : JpaRepository<ServicePharmaStandardDetail, UUID> {
    @Query(
        """
        select spsd.*, s.code as pharmaCode ,s.name as pharmaName,unit.name as unitName
        from hms.service_pharma_standard_dt spsd
            left join system.sys_pharma s on spsd.pharma_id = s.id and s.is_active = true and s.is_deleted = false
            left join system.sys_category unit on spsd.unit_id = unit.id and unit.is_active = true and unit.is_deleted = false
        where spsd.service_pharma_standard_id = :id
    """, nativeQuery = true
    )
    fun findAllByServiceUsageStandardId(id: UUID): List<ServicePharmaStandardDetailResponse>
    fun deleteAllByServicePharmaStandardId(servicePharmaStandardId: UUID)
}