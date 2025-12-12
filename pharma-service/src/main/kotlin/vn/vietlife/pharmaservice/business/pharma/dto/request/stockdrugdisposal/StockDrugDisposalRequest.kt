package vn.vietlife.pharmaservice.business.pharma.dto.request.stockdrugdisposal

import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class StockDrugDisposalRequest(
    var storageOutId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = LocalDate.now(),
    var stockCouncils: List<StockCouncil>? = emptyList(),
    var file: MultipartFile? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var note: String? = null,
    @field:Valid
    var items: List<@Valid StockDrugDetailItemRequest> = emptyList(),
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
    var id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    @field:Min(0)
    var quantity: Double? = null,
    @field:Min(0)
    var batchNumber: String? = null,

    var expireDate: LocalDateTime? = null,

    var priceCost: Double? = null,
    var reason: UUID? = null,
)