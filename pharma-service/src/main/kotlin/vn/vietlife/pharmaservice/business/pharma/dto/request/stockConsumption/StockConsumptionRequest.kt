package vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption

import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate

data class StockConsumptionRequest(
    @field:NotNull
    var storageOutId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = LocalDate.now(),
    var pharmaTypeId: Long? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var note: String? = null,
    var items: List<StockConsumptionItemRequest> = emptyList(),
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

data class StockConsumptionItemRequest(
    var id: Long? = null,
    @field:NotNull
    var pharmaId: Long,
    var unitId: Long? = null,
    @field:Min(0)
    @field:NotNull
    var quantity: Double? = null,
    @field:Min(0)
    var batchNumber: String,

    var expireDate: LocalDate? = null,

    var priceCost: Double,
    var totalCostValue: BigDecimal? = null,

    val docReceiptId: Long,
    val priceSell: BigDecimal? = null,

    ) {

}