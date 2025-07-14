package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.NotNull
import vn.vietlife.adminservice.constant.StorageRole

data class StorageUserRequest(
    var deletedIds: List<Long> = emptyList(),
    var storageData: List<StorageUserData> = emptyList(),
)

data class StorageUserData(
    @field:NotNull
    var userId: Long,
    @field:NotNull
    var storageRole: StorageRole,
)

data class SearchStorageUserRequest(
    val storageId: Long? = null,
    val keyword: String? = null,
    val userId: Long? = null,
)