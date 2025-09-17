package vn.vietlife.fileservice.dto.request

import vn.vietlife.core.constant.file.ObjectType
import java.util.*

data class SearchAttachmentRequest(
    var objectType: ObjectType? = null,
    var objectId: UUID? = null,
    var id: UUID? = null,
    var path: String? = null,
)
