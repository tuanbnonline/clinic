package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType
import vn.vietlife.utils.feign.config.MultipartFeignConfig
import vn.vietlife.utils.feign.dto.response.ObjectFileResponse

@FeignClient(name = "file-service", configuration = [MultipartFeignConfig::class])
interface FileClient {
    @GetMapping("/api/v1/file")
    fun getFileByPath(@RequestParam path: String): ByteArray?

    @PostMapping("/api/v1/file")
    fun uploadFile(@RequestParam channel: String, @RequestPart file: MultipartFile): ObjectFileResponse

    @PostMapping("/api/v1/file/upload-and-save", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadAndSave(
        @RequestPart(name = "file") file: MultipartFile,
        @RequestParam(name = "objectId") objectId: Long,
        @RequestParam(name = "objectType") objectType: FileObjectType,
        @RequestParam(name = "storageType") storageType: StorageType,
        @RequestParam(name = "channel") channel: String,
    ): ObjectFileResponse


}