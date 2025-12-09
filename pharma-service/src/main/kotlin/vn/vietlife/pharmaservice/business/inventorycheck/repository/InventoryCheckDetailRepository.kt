package vn.vietlife.pharmaservice.business.inventorycheck.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckDetail
import java.util.*

interface InventoryCheckDetailRepository : JpaRepository<InventoryCheckDetail, UUID> {
    fun findAllByInventoryCheckId(inventoryCheckId: UUID): List<InventoryCheckDetail>

    @Query(
        """
        select detail.*,p.name as pharmaName,p.code as pharmaCode
        from hms.inventory_check_detail detail
            left join system.sys_pharma p on detail.pharma_id = p.id and p.is_deleted = false
            left join system.sys_category unit on detail.unit_id = unit.id and unit.is_deleted = false
        where detail.inventory_check_id = :inventoryCheckId
        and detail.is_deleted = false
    """, nativeQuery = true
    )
    fun findDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetailProjection>

    @Query(
        """
       select d
        from InventoryCheckDetail d
        where d.isDeleted = false
        and d.inventoryCheckId = :inventoryCheckId
        and d.differenceQuantity > 0
        and d.isProcessed = false
        
    """
    )
    fun getPositiveDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetail>

    @Query(
        """
       select d
        from InventoryCheckDetail d
        where d.isDeleted = false
        and d.inventoryCheckId = :inventoryCheckId
        and d.differenceQuantity < 0
        and d.isProcessed = false
    """
    )
    fun getNegativeDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetail>

}