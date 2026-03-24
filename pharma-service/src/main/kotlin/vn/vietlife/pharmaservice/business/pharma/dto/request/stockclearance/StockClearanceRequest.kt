package vn.vietlife.pharmaservice.business.pharma.dto.request.stockclearance

import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockClearanceRequest(
    var storageOutId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = LocalDate.now(),
    var stockCouncils: List<StockCouncil>? = emptyList(),
    var file: MultipartFile? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var note: String? = null,
    var items: List<StockClearanceItemRequest> = emptyList(),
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

data class StockClearanceItemRequest(
    var id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    @field:Min(0)
    var quantity: Double? = null,
    @field:Min(0)
    var batchNumber: String? = null,
    var docReceiptId: UUID? = null,
    var docReceiptDate: LocalDate? = null,

    var expireDate: LocalDate? = null,

    var priceCost: Double? = null,
    var totalCostValue: BigDecimal? = null,
    var priceSell: Double? = null,
    var totalPayment: BigDecimal? = null,

    var reason: UUID? = null,
)