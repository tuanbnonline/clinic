package vn.vietlife.pharmaservice.business.inventorycheck.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckMember
import java.util.*

interface InventoryCheckMemberRepository : JpaRepository<InventoryCheckMember, UUID> {

    fun findAllByInventoryCheckId(inventoryCheckId: UUID): List<InventoryCheckMember>
}