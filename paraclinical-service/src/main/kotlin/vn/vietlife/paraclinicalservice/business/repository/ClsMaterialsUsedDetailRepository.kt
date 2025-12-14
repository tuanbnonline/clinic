package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paraclinicalservice.business.dto.response.ClsMaterialsUsedItemsProjection
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import java.util.*

interface ClsMaterialsUsedDetailRepository : JpaRepository<ClsMaterialsUsedDetail, UUID> {
    fun deleteAllByClsMaterialId(clsMaterialId: UUID)

    @Query(
        """
        select dt.*,sOrder.name as storageOrderName,sOut.name as storageOutName,
                pharma.name as pharmaName, pharma.code as pharmaCode,
                unit.name as unitName
        from hms.cls_materials_used_dt dt
            left join hms.cls_materials_used cls on dt.cls_material_id = cls.id
            left join system.sys_storage sOrder on sOrder.id = cls.storage_order_id and sOrder.is_deleted = false
            left join system.sys_storage sOut on sOut.id = cls.storage_out_id and sOut.is_deleted = false
            left join system.sys_pharma pharma on pharma.id = dt.pharma_id and pharma.is_deleted = false
            left join system.sys_category unit on unit.id = dt.unit and unit.is_deleted = false
        where dt.cls_material_id = :clsMaterialUsedId
    """, nativeQuery = true
    )
    fun getAllClsMaterialsUsedDetailByClsMaterialUsedId(clsMaterialUsedId: UUID): List<ClsMaterialsUsedItemsProjection>
}