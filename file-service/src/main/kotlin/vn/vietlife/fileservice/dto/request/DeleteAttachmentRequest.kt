package vn.vietlife.fileservice.dto.request

import java.util.*

data class DeleteAttachmentRequest(
    var paths: List<String> = listOf(),
    var ids: List<UUID> = listOf(),
)
