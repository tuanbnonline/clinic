package vn.vietlife.fileservice.dto

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.fileservice.entity.Attachment

data class FileAttachmentRequest(
    val file: MultipartFile,
    val attachment: Attachment,
    val channel: String,
)
