package vn.vietlife.fileservice.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.fileservice.contanst.ENDPOINT_PREFIX
import vn.vietlife.fileservice.dto.FileUploadRequest
import vn.vietlife.fileservice.dto.request.DeleteAttachmentRequest
import vn.vietlife.fileservice.dto.request.SearchAttachmentRequest
import vn.vietlife.fileservice.entity.Attachment
import vn.vietlife.fileservice.repository.AttachmentRepository
import vn.vietlife.minio.dto.ObjectFileDTO
import vn.vietlife.minio.services.FileService
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class StorageService(
    private val attachmentRepository: AttachmentRepository,
    private val fileService: FileService,
    private val requestUtils: RequestUtils,
    @Value("\${spring.application.name}") private val applicationName: String,
) {

    private fun createPathByObjectTypeAndObjectId(objectType: ObjectType, objectId: UUID): String {
        return UUID.randomUUID().toString()
    }

    private val mustConvertList = listOf("doc", "docx", "xlsx", "xls")

    fun getAttachmentById(id: UUID): Attachment {
        return attachmentRepository.findByIdAndIsDeleted(id) ?: throw RuntimeException("Attachment not found")
    }

    fun getAttachmentByPath(path: String): Attachment {
        return attachmentRepository.findFirstByStoragePathAndIsDeleted(path)
            ?: throw RuntimeException("Attachment not found")
    }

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
        val rs = uploadFile(request.objectType.toString(), request.file)
        val attachments = attachmentRepository.findByObjectIdAndObjectTypeAndIsDeleted(
            request.objectId,
            request.objectType
        )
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


    //New version


    fun searchAttachment(search: SearchAttachmentRequest, pageable: Pageable): Page<Attachment> {
        return attachmentRepository.searchAttachment(search, pageable)
    }

    fun previewResource(attachmentId: UUID): ResponseEntity<Resource>? {
        val document = getAttachmentById(attachmentId)
        return previewByPath(document.storagePath!!, document.fileExtension)
    }


    fun previewResourceByPath(path: String): ResponseEntity<Resource>? {
        val document = getAttachmentByPath(path)
        return previewByPath(document.storagePath!!, document.fileExtension)

    }

    private fun previewByPath(path: String, fileExtension: String?): ResponseEntity<Resource> {
        val fileBytes = fileService.getFile(path)
        val extension: String? = fileExtension
        if (extension != null) {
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
                .body(ByteArrayResource(fileBytes ?: byteArrayOf()))
        } else {
            return ResponseEntity.notFound().build()
        }

    }


    fun localSingleUpload(file: MultipartFile, objectId: UUID, objectType: ObjectType): Attachment? {
        return localMultiUpload(listOf(file), objectId, objectType).firstOrNull()
    }

    fun localMultiUpload(files: List<MultipartFile>, objectId: UUID, objectType: ObjectType): MutableList<Attachment> {
        val uploadFiles = fileService.uploadFiles(
            channel = createPathByObjectTypeAndObjectId(objectType, objectId),
            files = files,
        )
        val publicUrlPrefix = "/${applicationName}$ENDPOINT_PREFIX/public/files/download/path/"
        val attachments = uploadFiles.mapIndexed { index, objectFile ->
            Attachment.fromObjectFile(objectFile).apply {
                this.objectId = objectId
                this.objectType = objectType
                this.objectIndex = index
                this.publicUrl = "${publicUrlPrefix}${this.storagePath}"
            }
        }
        return attachmentRepository.saveAll(
            attachments
        )
    }

    fun getFileById(id: UUID): ByteArray? {
        return getAttachmentById(id).run {
            storagePath?.let {
                fileService.getFile(this.storagePath!!)
            } ?: throw RuntimeException("Storage path is null")
        }
    }

    fun deleteById(id: UUID): Attachment {
        return getAttachmentById(id).run {
            isDeleted = true
            attachmentRepository.save(this)
        }
    }

    fun deleteByPath(path: String): Attachment {
        return getAttachmentByPath(path).run {
            isDeleted = true
            attachmentRepository.save(this)
        }
    }

    fun editSingleFile(file: MultipartFile, objectId: UUID, objectType: ObjectType): Attachment? {
        return editMultipleFile(listOf(file), objectId, objectType, null).firstOrNull()
    }

    fun editMultipleFile(
        files: List<MultipartFile>,
        objectId: UUID,
        objectType: ObjectType,
        deletedIds: List<UUID>?,
    ): List<Attachment> {
        if (deletedIds == null) {
            deleteByObjectIdAndObjectType(objectId, objectType)
        } else {
            delete(DeleteAttachmentRequest(ids = deletedIds))
        }
        return localMultiUpload(files, objectId, objectType)
    }

    fun delete(request: DeleteAttachmentRequest): List<Attachment> {
        return attachmentRepository.findAllByStoragePathInAndIdInAndIsDeleted(request.paths, request.ids).map {
            it.isDeleted = true
            attachmentRepository.save(it)
        }

    }

    fun deleteByObjectIdAndObjectType(objectId: UUID, objectType: ObjectType): List<Attachment> {
        return attachmentRepository.findAllByObjectIdAndObjectTypeAndIsDeleted(objectId, objectType).map {
            it.isDeleted = true
            attachmentRepository.save(it)
        }
    }

    fun getByObjectIdAndObjectType(objectId: UUID, objectType: ObjectType): List<Attachment> {
        return attachmentRepository.findAllByObjectIdAndObjectTypeAndIsDeleted(objectId, objectType)
    }


}