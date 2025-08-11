package vn.vietlife.utils.feign.dto.request

data class StorageBatchUsed(
    val storageStockQuantityId: Long,
    val quantity: Double,
) {
}