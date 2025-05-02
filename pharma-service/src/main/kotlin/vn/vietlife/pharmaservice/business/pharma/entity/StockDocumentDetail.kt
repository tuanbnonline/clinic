package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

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
    var quantity: Int? = null,
    var purchasePrice: Double? = null,
    var costPrice: Double? = null,
    var priceTypeId: Long? = null,
    var vatRate: Double? = null,
    var vatValue: Double? = null,
    var totalPurchaseValue: Double? = null,
    var totalCostValue: Double? = null,
    var status: String? = null,
    var pharmaResourceId: Long? = null,
    var docRef: Long? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()

enum class StockDocumentDetailStatus {
    WAITING_EXPORT,
    EXPORTED,
}