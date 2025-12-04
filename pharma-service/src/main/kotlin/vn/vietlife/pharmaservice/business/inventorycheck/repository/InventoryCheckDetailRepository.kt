package vn.vietlife.pharmaservice.business.inventorycheck.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckDetail
import java.util.*

interface InventoryCheckDetailRepository : JpaRepository<InventoryCheckDetail, UUID> {
    fun findAllByInventoryCheckId(inventoryCheckId: UUID): List<InventoryCheckDetail>

}