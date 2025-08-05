package vn.vietlife.fileservice.service

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.fileservice.dto.FileUploadRequest
import vn.vietlife.fileservice.entity.Attachment
import vn.vietlife.fileservice.repository.AttachmentRepository
import vn.vietlife.minio.dto.ObjectFileDTO
import vn.vietlife.minio.services.FileService

@Service
class StorageService(
    private val attachmentRepository: AttachmentRepository,
    private val fileService: FileService,
) {
    private val mustConvertList = listOf("doc", "docx", "xlsx", "xls")

    fun getFile(path: String): ByteArray? {
        return fileService.getFile(path)
    }

    fun uploadFile(channel: String, file: MultipartFile): ObjectFileDTO {
        return fileService.uploadFiles(channel, listOf(file)).run {
            if (this.isEmpty()) {
                throw RuntimeException("Can't upload files")
            }
            this.first()
        }
    }

    fun uploadFiles(channel: String, files: List<MultipartFile>): List<ObjectFileDTO> {
        return fileService.uploadFiles(channel, files)
    }

    fun uploadAndSave(request: FileUploadRequest): Attachment {
        val rs = uploadFile(request.objectType.name, request.file)
        val attachments = attachmentRepository.findByObjectIdAndObjectType(request.objectId, request.objectType)
        val attachmentNew = if (attachments.isEmpty()) {
            attachmentRepository.save(
                Attachment(
                    id = null,
                    objectId = request.objectId,
                    objectType = request.objectType,
                    fileName = rs.fileName,
                    fileSize = rs.fileSize,
                    fileExtension = rs.fileName?.substringAfterLast("."),
                    storagePath = rs.filePath,
                    fileTitle = rs.fileName,
                )
            )
        } else {
            attachments.first().apply {
                this.objectId = request.objectId
                this.fileName = rs.fileName
                this.fileSize = rs.fileSize
                this.fileExtension = rs.fileName?.substringBeforeLast(".")
                this.objectType = request.objectType
                this.storagePath = rs.filePath
                this.fileTitle = rs.fileName
            }
        }
        return attachmentRepository.save(attachmentNew)
    }

    fun previewResource(attachmentId: Long): ResponseEntity<Resource>? {
        val document = attachmentRepository.findById(attachmentId)
        if (document.isPresent) {
            val fileBytes = fileService.getFile(document.get().storagePath!!)
            val extension: String = document.get().fileExtension!!
            if (extension == "pdf") return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
                .contentType(MediaType.parseMediaType("application/pdf"))
                .body(ByteArrayResource(fileBytes!!))
//            if (mustConvertList.contains(extension)) {
//                val result = ByteArrayResource(convertService.exportPdf(fileBytes))
//                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
//                    .contentType(MediaType.parseMediaType("application/pdf")).body(result)
//            }
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
                .contentType(MediaType.parseMediaType("image/jpeg"))
                .body(ByteArrayResource(fileBytes!!))
        }
        throw java.lang.RuntimeException("File not found!")
    }
}