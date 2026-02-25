package vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue

import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.time.LocalDate
import java.util.*

data class StockIssueRequest(
    var date: LocalDate? = LocalDate.now(),
//    var time: LocalTime? = null,
    var purposeId: UUID? = null,
    var storageOutId: UUID? = null,
    var storageInId: UUID? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
//    var approveTime: LocalTime? = null,
    var note: String? = null,
    var empCreateId: UUID? = null,
    var empCreateName: String? = null,

    var stockIssueDetails: List<StockIssueDetailRequest> = emptyList(),
) {
    fun toStockDocument(): StockDocument {
        return StockDocument(
            date = date,
            purposeId = purposeId,
            storageOutId = storageOutId,
            storageInId = storageInId,
            pharmaTypeId = pharmaTypeId,
            status = status,
            note = note,
            empCreateId = empCreateId,
            empCreateName = empCreateName,
        )
    }

}

data class StockIssueDetailRequest(
    var id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    @field:Min(0)
    var requestQuantity: Double? = null,
    @field:Min(0)
    var stockAmount: Int? = null,

    )