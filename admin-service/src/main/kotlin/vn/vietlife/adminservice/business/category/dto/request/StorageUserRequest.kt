package vn.vietlife.adminservice.business.category.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.admin.StorageRole
import java.util.*

data class StorageUserRequest(
    var deletedIds: List<UUID> = emptyList(),
    var storageData: List<StorageUserData> = emptyList(),
)

data class StorageUserData(
    @field:NotNull
    var userId: UUID,
    @field:NotNull
    var storageRole: StorageRole,
)

data class SearchStorageUserRequest(
    val storageId: UUID? = null,
    val keyword: String? = null,
    val userId: UUID? = null,
    @JsonIgnore
    var siteId: UUID? = null,

    var includeParent: Boolean = false,
)