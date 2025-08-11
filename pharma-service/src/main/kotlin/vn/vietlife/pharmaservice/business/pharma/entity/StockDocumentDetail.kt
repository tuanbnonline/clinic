package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.pharmaservice.business.constant.StockDocumentDetailStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "pharma_stock_document_detail")
class StockDocumentDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var psdId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Int? = null,
    var quantity: Double? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var priceTypeId: UUID? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var status: StockDocumentDetailStatus? = null,
    var pharmaResourceId: UUID? = null,
    var docRef: UUID? = null,
    var expireDate: LocalDate? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var totalPayment: BigDecimal? = null,
    var stockAmount: Double? = null,
    var reason: UUID? = null,
    var docReceiptId: UUID? = null,
) : BaseEntity()

