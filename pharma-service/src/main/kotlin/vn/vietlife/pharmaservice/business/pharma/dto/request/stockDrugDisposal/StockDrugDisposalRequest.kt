package vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal

import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.time.LocalDate
import java.time.LocalDateTime

data class StockDrugDisposalRequest(
    var storageOutId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = LocalDate.now(),
    var stockCouncils: List<StockCouncil>? = emptyList(),
    var file: MultipartFile? = null,
    var pharmaTypeId: Long? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var note: String? = null,
    var items: List<StockDrugDetailItemRequest> = emptyList(),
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

data class StockDrugDetailItemRequest(
    var id: Long? = null,
    @field:NotNull
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    @field:Min(0)
    var quantity: Double? = null,
    @field:Min(0)
    var batchNumber: String? = null,

    var expireDate: LocalDateTime? = null,

    var priceCost: Double? = null,
    var reason: Long? = null,
) {

}