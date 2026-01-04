package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "STORAGE_STOCK_QUANTITY", name = "Tồn kho")
@Entity
@Table(schema = "hms", name = "storage_stock_quantity")
class StorageStockQuantity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,
) : BaseEntity()