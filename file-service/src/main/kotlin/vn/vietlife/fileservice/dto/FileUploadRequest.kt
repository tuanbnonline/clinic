package vn.vietlife.fileservice.dto

import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType

data class FileUploadRequest(
    val file: MultipartFile,
    val objectId: Long,
    val objectType: String,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String,
)
