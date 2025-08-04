package vn.vietlife.fileservice.controller

import org.springframework.core.io.Resource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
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

    @PostMapping("/save-attachment")
    fun uploadAndSaveAttachment(
        @ModelAttribute request: FileUploadRequest,
        @RequestPart file: MultipartFile,
    ): Attachment {
        return storageService.uploadAndSave(request, file)
    }

    @GetMapping("/preview/{attachmentId}")
    fun getFilePreview(@PathVariable attachmentId: Long): ResponseEntity<Resource>? {
        return storageService.previewResource(attachmentId)
    }


}