package vn.vietlife.utils.feign.dto.request

import java.util.*

data class StorageBatchUsed(
    val storageStockQuantityId: UUID,
    val quantity: Double,
) {
}