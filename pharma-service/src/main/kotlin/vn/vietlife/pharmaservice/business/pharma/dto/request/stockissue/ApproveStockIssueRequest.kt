package vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue

import java.util.*

data class ApproveStockIssueRequest(
    var items: List<ApproveStockIssueItemRequest> = emptyList(),
)

data class ApproveStockIssueItemRequest(
    var psdDetailId: UUID,
    var approvedQuantity: Double,
)