package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.StorageType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.utils.feign.config.MultipartFeignConfig
import vn.vietlife.utils.feign.dto.request.file.DeleteAttachmentFeignRequest
import vn.vietlife.utils.feign.dto.response.ObjectFileResponse
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(name = "file-service", configuration = [MultipartFeignConfig::class])
interface FileClient {
    @GetMapping("/api/v1/file")
    fun getFileByPath(@RequestParam path: String): ByteArray?

    @PostMapping("/api/v1/file")
    fun uploadFile(@RequestParam channel: String, @RequestPart file: MultipartFile): ObjectFileResponse

    @PostMapping("/api/v1/file/upload-and-save", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadAndSave(
        @RequestPart(name = "file") file: MultipartFile,
        @RequestParam(name = "objectId") objectId: UUID,
        @RequestParam(name = "objectType") objectType: String,
        @RequestParam(name = "storageType") storageType: StorageType,
        @RequestParam(name = "channel") channel: String,
    ): ObjectFileResponse


    // ========== Upload ==========
    @PostMapping("/local/upload")
    fun uploadLocalSingleFile(
        @RequestPart("file") file: MultipartFile,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<AttachmentFeignResponse>

    @PostMapping("/local/multi-upload")
    fun uploadLocalMultipleFiles(
        @RequestPart("files") files: List<MultipartFile>,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

    // ========== Edit ==========
    @PutMapping("/local/upload")
    fun editSingleFile(
        @RequestPart("file") file: MultipartFile,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<AttachmentFeignResponse>

    @PutMapping("/local/multi-upload")
    fun editMultipleFiles(
        @RequestPart("files") files: List<MultipartFile>,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

    // ========== Delete ==========
    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID): FeignResponse<AttachmentFeignResponse>

    @DeleteMapping("/path/{path}")
    fun deleteByPath(@PathVariable path: String): FeignResponse<AttachmentFeignResponse>

    @DeleteMapping
    fun delete(@RequestBody request: DeleteAttachmentFeignRequest): FeignResponse<List<AttachmentFeignResponse>>

    @DeleteMapping("/by-object-id-and-object-type")
    fun deleteByObjectIdAndObjectType(
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<AttachmentFeignResponse>


}