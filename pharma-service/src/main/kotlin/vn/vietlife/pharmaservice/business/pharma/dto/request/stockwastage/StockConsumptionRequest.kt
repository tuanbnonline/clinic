package vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockWastageRequest(
    @field:NotNull
    var storageOutId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = LocalDate.now(),
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.EXPORTED,
    var note: String? = null,
    var items: List<StockWastageItemRequest> = emptyList(),
) {
    fun toStockDocument(): StockDocument {
        return StockDocument(
            storageOutId = storageOutId,
            deliveryPersonId = deliveryPersonId,
            deliveryPerson = deliveryPerson,
            date = date,
            pharmaTypeId = pharmaTypeId,
            status = status,
            note = note,
        )
    }

}

data class StockWastageItemRequest(
    var id: Long? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    @field:Min(0)
    @field:NotNull
    var quantity: Double? = null,
    @field:Min(0)
    var batchNumber: String,

    var expireDate: LocalDate? = null,

    var priceCost: Double,
    var pricePurchase: Double,
    var totalCostValue: BigDecimal? = null,

    val docReceiptId: UUID,
    val docRef: UUID,
    val priceSell: BigDecimal? = null,

    )