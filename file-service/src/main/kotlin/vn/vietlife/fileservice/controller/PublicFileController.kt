package vn.vietlife.fileservice.controller

import org.springframework.core.io.Resource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.fileservice.service.StorageService
import java.util.*

@RestController
@RequestMapping("/api/v1/public/file")
class PublicFileController(
    private val storageService: StorageService,
) {
    @GetMapping("/preview/{attachmentId}")
    fun previewById(@PathVariable attachmentId: UUID): ResponseEntity<Resource>? =
        storageService.previewResource(attachmentId)

    @GetMapping("/preview/path/{path}")
    fun previewByPath(@PathVariable path: String): ResponseEntity<Resource>? =
        storageService.previewResourceByPath(path)

    //Get file
    @GetMapping("/download/path/{path}")
    fun downloadFileByPath(@PathVariable path: String): ByteArray? {
        return storageService.getFile(path)
    }

    @GetMapping("/download/{id}")
    fun downloadFileById(@PathVariable id: UUID): ByteArray? {
        return storageService.getFileById(id)
    }

}