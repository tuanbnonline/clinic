package vn.vietlife.pharmaservice.business.pharma.dto.request

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class StockDocumentDetailRequestDTO(
    var psdId: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    @field:NotNull
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Int? = null,
    @field:NotNull
    @field:Min(0)
    var quantity: Double? = null,
    @field:Min(0)
    var purchasePrice: BigDecimal? = null,
    @field:Min(0)
    var costPrice: BigDecimal? = null,
    var priceTypeId: UUID? = null,
    @field:Min(0)
    var vatRate: Double? = null,
    @field:Min(0)
    var vatValue: BigDecimal? = null,
    @field:Min(0)
    var totalPurchaseValue: BigDecimal? = null,
    @field:Min(0)
    var totalCostValue: BigDecimal? = null,
    var status: String? = null,
    var pharmaResourceId: UUID? = null,
    @field:NotNull
    var expireDate: LocalDateTime? = null,
    var docRef: UUID? = null,
    var docReceiptId: UUID? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
)
