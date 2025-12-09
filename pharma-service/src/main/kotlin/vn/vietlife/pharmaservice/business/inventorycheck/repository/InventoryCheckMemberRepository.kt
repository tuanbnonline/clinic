package vn.vietlife.pharmaservice.business.inventorycheck.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckMemberProjection
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckMember
import java.util.*

interface InventoryCheckMemberRepository : JpaRepository<InventoryCheckMember, UUID> {

    fun findAllByInventoryCheckId(inventoryCheckId: UUID): List<InventoryCheckMember>

    @Query(
        """
        select m.*,e.code as employeeCode,e.full_name as employeeName,position.name as positionName, representative.name as representativeName
        from hms.inventory_check_member m 
            left join system.sys_employee e on m.employee_id = e.id and e.is_deleted = false
            left join system.sys_category position on m.position = position.id and position.is_deleted = false
            left join system.sys_category representative on m.representative_id = representative.id and representative.is_deleted = false
        where m.inventory_check_id = :inventoryCheckId
        and m.is_deleted = false
    """, nativeQuery = true
    )
    fun findDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckMemberProjection>
}