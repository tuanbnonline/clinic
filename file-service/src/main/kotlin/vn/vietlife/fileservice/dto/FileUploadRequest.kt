package vn.vietlife.fileservice.dto

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType

data class FileUploadRequest(
    val file: MultipartFile,
    val objectId: Long,
    val objectType: FileObjectType,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String,
)
