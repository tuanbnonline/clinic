package vn.vietlife.fileservice.dto

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.StorageType
import java.util.*

data class FileUploadRequest(
    val file: MultipartFile,
    val objectId: UUID,
    val objectType: String,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String,
)
