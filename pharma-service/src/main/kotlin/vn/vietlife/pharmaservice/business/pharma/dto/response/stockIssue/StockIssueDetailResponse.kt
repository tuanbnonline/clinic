package vn.vietlife.pharmaservice.business.pharma.dto.response.stockIssue

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockIssueDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.time.LocalDate

//Chi tiết phiếu điều chuyển
data class StockIssueDetailResponse(
    var id: Long? = null,
    var storageOutId: Long? = null,
    var storageOutName: String? = null,
    var storageInId: Long? = null,
    var storageInName: String? = null,
    var pharmaTypeId: Long? = null,
    var pharmaTypeName: String? = null,
    var createdBy: Long? = null,
    var createdByName: String? = null,
    var status: StockDocumentStatus? = null,
    var purposeId: Long? = null,
    var purposeName: String? = null,
    var note: String? = null,
    var date: LocalDate? = null,
    var stockIssueItems: List<StockIssueDetailItemProjection> = emptyList(),
) {
    constructor(sd: StockDocument) : this(
        storageOutId = sd.storageOutId,
        storageInId = sd.storageInId,
        pharmaTypeId = sd.pharmaTypeId,
        status = sd.status,
        purposeId = sd.purposeId,
        createdBy = sd.createdBy,
        note = sd.note,
        date = sd.date,
    )
}

data class StockIssueItemResponse(
    val id: Long? = null,
    val pharmaId: Long? = null,
    val unitId: Long? = null,
    val quantity: Int? = null,
)