package vn.vietlife.utils.feign.dto.request

import java.util.*

class PlusStockQuantityFeignRequest(
    var storageId: UUID,
    var pharmaId: UUID,
    var batchNumber: String,
    var docRef: UUID,
    var augment: Double,
) {
}