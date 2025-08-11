package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.pharmaservice.business.constant.StockDocumentDetailStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "pharma_stock_document_detail")
class StockDocumentDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var psdId: Long? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: Long? = null,
    var requestQuantity: Int? = null,
    var quantity: Double? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var priceTypeId: Long? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var status: StockDocumentDetailStatus? = null,
    var pharmaResourceId: Long? = null,
    var docRef: Long? = null,
    var expireDate: LocalDate? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var totalPayment: BigDecimal? = null,
    var stockAmount: Double? = null,
    var reason: Long? = null,
    var docReceiptId: Long? = null,
) : BaseEntity()

