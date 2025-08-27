package vn.vietlife.pharmaservice.business.pharmaStandard.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.StoragePharmaStandardDetailResponse
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.StoragePharmaStandardDetail
import java.util.*

interface StoragePharmaStandardDetailRepository : JpaRepository<StoragePharmaStandardDetail, UUID> {
    @Query(
        """
        select spsd.*, s.code as pharmaCode ,s.name as pharmaName,unit.name as unitName
        from hms.storage_pharma_standard_dt spsd
            left join system.sys_pharma s on spsd.pharma_id = s.id and s.is_active = true and s.is_deleted = false
            left join system.sys_category unit on spsd.unit_id = unit.id and unit.is_active = true and unit.is_deleted = false
        where spsd.storage_usage_standard_id = :id
    """, nativeQuery = true
    )
    fun findAllByStorageUsageStandardId(id: UUID): List<StoragePharmaStandardDetailResponse>
    fun deleteAllByStorageUsageStandardId(storageUsageStandardId: UUID)
}