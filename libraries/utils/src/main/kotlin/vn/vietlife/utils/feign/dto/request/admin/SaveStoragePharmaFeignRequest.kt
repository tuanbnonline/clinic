package vn.vietlife.utils.feign.dto.request.admin

import java.util.*

data class SaveStoragePharmaFeignRequest(
    val ids: List<UUID>,
    val storageId: UUID,
    val siteId: UUID,
)
