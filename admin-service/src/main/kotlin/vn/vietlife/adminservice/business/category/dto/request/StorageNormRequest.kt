package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.util.*

data class StorageNormRequest(
    var deletedIds: List<UUID> = emptyList(),
    var storageNormData: List<StorageNormData> = emptyList(),
)

data class StorageNormData(
    @field:NotNull
    var pharmaId: UUID,

    @field:Min(0)
    var quantity: Int? = null,

    @field:Min(0)
    var quantityAlert: Int? = null,
)

data class SearchStorageNormRequest(
    val storageId: UUID? = null,
    val keyword: String? = null,
)