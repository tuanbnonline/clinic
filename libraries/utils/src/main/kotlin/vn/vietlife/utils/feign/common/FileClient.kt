package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import vn.vietlife.utils.feign.config.MultipartFeignConfig
import vn.vietlife.utils.feign.dto.request.file.DeleteAttachmentFeignRequest
import vn.vietlife.utils.feign.dto.response.ObjectFileResponse
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

// P1: file-service hợp nhất vào platform-service; contextId giữ bean tách biệt
@FeignClient(name = "platform-service", contextId = "fileClient", configuration = [MultipartFeignConfig::class])
interface FileClient {
    @GetMapping("/api/v1/file")
    fun getFileByPath(@RequestParam path: String): ByteArray?

    @GetMapping("/api/v1/file/by-object-id-and-object-type")
    fun getByObjectIdAndObjectType(
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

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
    @PostMapping("/api/v1/file/local/upload", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadLocalSingleFile(
        @RequestPart file: MultipartFile,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<AttachmentFeignResponse>

    @PostMapping("/api/v1/file/local/multi-upload", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadLocalMultipleFiles(
        @RequestPart files: List<MultipartFile>,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

    // ========== Edit ==========
    @PutMapping("/api/v1/file/local/upload", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun editSingleFile(
        @RequestPart("file") file: MultipartFile,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<AttachmentFeignResponse>

    @PutMapping("/api/v1/file/local/multi-upload", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun editMultipleFiles(
        @RequestPart("files") files: List<MultipartFile>,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

    // ========== Delete ==========
    @DeleteMapping("/api/v1/file/{id}")
    fun deleteById(@PathVariable id: UUID): FeignResponse<AttachmentFeignResponse>

    @DeleteMapping("/api/v1/file/path/{path}")
    fun deleteByPath(@PathVariable path: String): FeignResponse<AttachmentFeignResponse>

    @DeleteMapping("/api/v1/file")
    fun delete(@RequestBody request: DeleteAttachmentFeignRequest): FeignResponse<List<AttachmentFeignResponse>>

    @DeleteMapping("/api/v1/file/by-object-id-and-object-type")
    fun deleteByObjectIdAndObjectType(
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

    @PostMapping("/api/v1/file/local/multi-copy")
    fun copyLocalMultipleFiles(
        @RequestParam srcObjectId: UUID,
        @RequestParam srcObjectType: ObjectType,
        @RequestParam dstObjectId: UUID,
        @RequestParam dstObjectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

    @PostMapping("/api/v1/file/local/multi-copy-attachment")
    fun copyLocalMultipleFiles(
        @RequestParam srcAttachmentIds: Set<UUID>,
        @RequestParam dstObjectId: UUID,
        @RequestParam dstObjectType: ObjectType,
    ): FeignResponse<List<AttachmentFeignResponse>>

}