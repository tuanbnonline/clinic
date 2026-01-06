package vn.vietlife.pharmaservice.business.inventorycheck.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.InventoryCheckStatusEnumType
import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "INVENTORY_CHECK", name = "Kiểm kê")
@Entity
@Table(schema = "hms", name = "inventory_check")
class InventoryCheck(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var storageId: UUID? = null,
    var periodId: UUID? = null,
    var plannedDate: LocalDate? = null,
    var actualDate: LocalDate? = null,
    var purpose: String? = null,
    var conclusion: String? = null,
    var isProcessed: Boolean? = null,
    @Type(InventoryCheckStatusEnumType::class)
    @Column(columnDefinition = "hms.inventory_check_status")
    var status: InventoryCheckStatus? = null,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}