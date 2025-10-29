package vn.vietlife.utils.feign.dto.request

import vn.vietlife.core.constant.file.StorageType
import java.util.*

data class FileUploadRequest(
    val objectId: UUID,
    val objectType: String?,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String? = null
)
