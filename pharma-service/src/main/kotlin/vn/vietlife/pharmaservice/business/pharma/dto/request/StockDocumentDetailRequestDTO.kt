package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.math.BigDecimal
import java.time.LocalDateTime

data class StockDocumentDetailRequestDTO(
    var psdId: Long? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: Long? = null,
    var requestQuantity: Int? = null,
    var quantity: Double? = null,
    var purchasePrice: BigDecimal? = null,
    var costPrice: BigDecimal? = null,
    var priceTypeId: Long? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var status: String? = null,
    var pharmaResourceId: Long? = null,
    var expireDate: LocalDateTime? = null,
    var docRef: Long? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
)
