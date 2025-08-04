package vn.vietlife.fileservice.dto

import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType

data class FileUploadRequest(
    val objectId: Long,
    val objectType: FileObjectType,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String,
)
