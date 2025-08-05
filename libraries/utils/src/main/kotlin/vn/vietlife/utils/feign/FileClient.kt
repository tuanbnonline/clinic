package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.feign.dto.request.FileUploadRequest
import vn.vietlife.utils.feign.dto.response.ObjectFileResponse

@FeignClient(name = "file-service")
interface FileClient {
    @GetMapping("/api/v1/file")
    fun getFileByPath(@RequestParam path: String): ByteArray?

    @PostMapping("/api/v1/file")
    fun uploadFile(@RequestParam channel: String, @RequestPart file: MultipartFile): ObjectFileResponse

    @PostMapping("/api/v1/file/upload-and-save")
    fun uploadAndSave(
        @ModelAttribute request: FileUploadRequest,
        @RequestPart file: MultipartFile,
    ): ObjectFileResponse


}