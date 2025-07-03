package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull

data class StorageNormRequest(
    var deletedIds: List<Long> = emptyList(),
    var storageNormData: List<StorageNormData> = emptyList(),
)

data class StorageNormData(
    @field:NotNull
    var pharmaId: Long,

    @field:Min(0)
    var quantity: Int? = null,

    @field:Min(0)
    var quantityAlert: Int? = null,
)

data class SearchStorageNormRequest(
    val storageId: Long? = null,
    val keyword: String? = null,
)