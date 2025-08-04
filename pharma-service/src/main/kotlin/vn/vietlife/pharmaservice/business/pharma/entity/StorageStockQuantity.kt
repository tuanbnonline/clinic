package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "storage_stock_quantity")
class StorageStockQuantity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var docRef: Long? = null,
    var docDate: LocalDate? = null,
    var quantity: Double? = null,
    var expireDate: LocalDateTime? = null,
) : BaseEntity()