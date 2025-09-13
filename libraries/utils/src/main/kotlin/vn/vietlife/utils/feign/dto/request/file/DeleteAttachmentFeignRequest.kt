package vn.vietlife.utils.feign.dto.request.file

import java.util.*

data class DeleteAttachmentFeignRequest(
    var paths: List<String> = listOf(),
    var ids: List<UUID> = listOf(),
)
