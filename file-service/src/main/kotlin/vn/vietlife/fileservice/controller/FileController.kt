package vn.vietlife.fileservice.controller

import org.springframework.core.io.Resource
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType
import vn.vietlife.fileservice.dto.FileUploadRequest
import vn.vietlife.fileservice.entity.Attachment
import vn.vietlife.fileservice.service.StorageService
import vn.vietlife.minio.dto.ObjectFileDTO

@RestController
@RequestMapping("/api/v1/file")
class FileController(
    private val storageService: StorageService,
) {
    @GetMapping
    fun getFileByPath(@RequestParam path: String): ByteArray? {
        return storageService.getFile(path)
    }

    @PostMapping
    fun uploadFile(@RequestParam channel: String, @RequestPart file: MultipartFile): ObjectFileDTO {
        return storageService.uploadFile(channel, file)
    }

    @PostMapping("/upload-and-save", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadAndSaveAttachment(
        @RequestPart(name = "file") file: MultipartFile,
        @RequestParam(name = "objectId") objectId: Long,
        @RequestParam(name = "objectType") objectType: FileObjectType,
        @RequestParam(name = "storageType") storageType: StorageType,
        @RequestParam(name = "channel") channel: String,
    ): Attachment {
        val request = FileUploadRequest(
            file = file,
            objectId = objectId,
            objectType = objectType,
            storageType = storageType,
            channel = channel
        )
        return storageService.uploadAndSave(request)
    }

    @GetMapping("/preview/{attachmentId}")
    fun getFilePreview(@PathVariable attachmentId: Long): ResponseEntity<Resource>? {
        return storageService.previewResource(attachmentId)
    }


}