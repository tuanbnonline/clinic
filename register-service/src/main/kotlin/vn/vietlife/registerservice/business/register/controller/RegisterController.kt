package vn.vietlife.registerservice.business.register.controller

import org.springframework.core.io.InputStreamResource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.minio.service.MinioService
import vn.vietlife.registerservice.business.register.dto.RegisterDTO

@RestController
@RequestMapping("/api/v1/register")
class RegisterController(
    private val minioService: MinioService,
) {

    @PostMapping("/upload")
    fun upload(@ModelAttribute registerDTO: RegisterDTO): ResponseEntity<String> {
        val versionId = minioService.upload(registerDTO.file!!)
        return ResponseEntity.ok("Upload thành công - versionId: $versionId")
    }

    @GetMapping("/download/{filename}")
    fun download(
        @PathVariable filename: String,
        @RequestParam(required = false) versionId: String?
    ): ResponseEntity<InputStreamResource> {
        val inputStream = minioService.download(filename, versionId)
        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=\"$filename\"")
            .body(InputStreamResource(inputStream))
    }

    @DeleteMapping("/delete/{filename}")
    fun delete(
        @PathVariable filename: String,
        @RequestParam(required = false) versionId: String?
    ): ResponseEntity<String> {
        minioService.delete(filename, versionId)
        return ResponseEntity.ok("Xoá thành công")
    }
}