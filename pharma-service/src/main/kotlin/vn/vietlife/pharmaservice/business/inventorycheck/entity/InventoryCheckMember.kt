package vn.vietlife.pharmaservice.business.inventorycheck.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "inventory_check_member")
class InventoryCheckMember(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var inventoryCheckId: UUID? = null,
    var employeeId: UUID? = null,
    var position: UUID? = null,
    var representativeId: UUID? = null,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}