package vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity

import java.util.*

class PlusStockQuantityRequest(
    var storageId: UUID,
    var pharmaId: UUID,
    var batchNumber: String,
    var docRef: UUID,
    var augment: Double,
) {
}