package vn.vietlife.pharmaservice.business.inventorycheck.entity

import jakarta.persistence.*
import vn.vietlife.pharmaservice.business.common.StorageStockBase
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "inventory_check_detail")
class InventoryCheckDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var inventoryCheckId: UUID? = null,
    override var pharmaId: UUID? = null,
    override var unitId: UUID? = null,
    override var batchNumber: String? = null,
    var bookQuantity: BigDecimal? = null,
    var actualQuantity: BigDecimal? = null,
    var differenceQuantity: BigDecimal? = null,
    var isDeleted: Boolean? = false,
    override var storageId: UUID? = null,
    override var expireDate: LocalDate? = null,
    override var docRef: UUID? = null,
    override var docDate: LocalDate? = null,
    override var priceSell: BigDecimal? = null,
    override var priceCost: BigDecimal? = null,
    override var pricePurchase: BigDecimal? = null,
    override var quantity: Double? = null,
    var isProcessed: Boolean? = false,
) : BaseEntity(), StorageStockBase
