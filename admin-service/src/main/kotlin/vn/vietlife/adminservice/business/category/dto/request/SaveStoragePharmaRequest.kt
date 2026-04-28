package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SaveStoragePharmaRequest(
    val ids: List<UUID>,
    val storageId: UUID,
    val siteId: UUID,
)
