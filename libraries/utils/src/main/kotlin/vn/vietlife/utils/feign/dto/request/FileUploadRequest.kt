package vn.vietlife.utils.feign.dto.request

import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType

data class FileUploadRequest(
    val objectId: Long,
    val objectType: FileObjectType?,
    val storageType: StorageType = StorageType.LOCAL,
)
