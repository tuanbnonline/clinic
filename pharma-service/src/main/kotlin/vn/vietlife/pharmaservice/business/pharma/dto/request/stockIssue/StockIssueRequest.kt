package vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue

import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.time.LocalDate

data class StockIssueRequest(
    var date: LocalDate? = LocalDate.now(),
//    var time: LocalTime? = null,
    var purposeId: Long? = null,
    var storageOutId: Long? = null,
    var storageInId: Long? = null,
    var pharmaTypeId: Long? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
//    var approveTime: LocalTime? = null,
    var note: String? = null,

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
        )
    }

}

data class StockIssueDetailRequest(
    var id: Long? = null,
    @field:NotNull
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    @field:Min(0)
    var requestQuantity: Int? = null,
    @field:Min(0)
    var stockAmount: Int? = null,
) {

}