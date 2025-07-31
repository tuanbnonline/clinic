package vn.vietlife.fileservice.service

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
                    objectId = request.objectId,
                    fileName = rs.fileName,
                    fileSize = rs.fileSize,
                    fileExtension = rs.fileName?.substringBeforeLast("."),
                    objectType = request.objectType,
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

}