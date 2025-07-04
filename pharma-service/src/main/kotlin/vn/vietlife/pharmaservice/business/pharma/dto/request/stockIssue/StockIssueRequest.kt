package vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue

import org.jetbrains.annotations.NotNull
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.time.LocalDate

data class StockIssueRequest(
    var date: LocalDate? = LocalDate.now(),
//    var time: LocalTime? = null,
    var purposeId: Long? = null,
    var storageOutId: Long? = null,
    var storageInId: Long? = null,
    var type: StockDocumentType? = StockDocumentType.PL,
    var pharmaType: Long? = null,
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
            type = type,
            pharmaTypeId = pharmaType,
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
    var planning: Int? = null,
    var quantity: Int? = null,
    var stockAmount: Int? = null,
    var stockBase: Int? = null,
    var usedQuantity: Int? = null,
    var quantityApproved: Int? = null,
) {

}