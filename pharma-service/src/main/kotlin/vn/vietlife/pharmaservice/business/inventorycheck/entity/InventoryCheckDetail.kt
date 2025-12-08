package vn.vietlife.pharmaservice.business.inventorycheck.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "inventory_check_detail")
class InventoryCheckDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var inventoryCheckId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var batchNumber: String? = null,
    var bookQuantity: BigDecimal? = null,
    var actualQuantity: BigDecimal? = null,
    var differenceQuantity: BigDecimal? = null,
    var isDeleted: Boolean? = false,
    var isProcessed: Boolean? = false,
    var docRef: UUID? = null,
    var expireDate: LocalDate? = null,
) : BaseEntity() {
}