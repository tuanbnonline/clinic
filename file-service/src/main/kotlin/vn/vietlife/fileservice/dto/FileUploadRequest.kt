package vn.vietlife.fileservice.dto

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import java.util.*

data class FileUploadRequest(
    val file: MultipartFile,
    val objectId: UUID,
    val objectType: ObjectType,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String,
)
