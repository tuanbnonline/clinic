package vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockIssueDetailItemProjection
import java.time.LocalDate
import java.util.*

//Chi tiết phiếu điều chuyển
data class StockIssueDetailResponse(
    var id: UUID? = null,
    var code: String? = null,
    var storageOutId: UUID? = null,
    var storageOutName: String? = null,
    var storageInId: UUID? = null,
    var storageInName: String? = null,
    var pharmaTypeId: UUID? = null,
    var pharmaTypeName: String? = null,
    var createdBy: UUID? = null,
    var createdByName: String? = null,
    var empCreateId: UUID? = null,
    var empCreateName: String? = null,
    var status: StockDocumentStatus? = null,
    var purposeId: UUID? = null,
    var purposeName: String? = null,
    var note: String? = null,
    var date: LocalDate? = null,
    var stockIssueItems: List<StockIssueDetailItemProjection> = emptyList(),
)
