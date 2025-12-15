package vn.vietlife.fileservice.controller

import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import vn.vietlife.fileservice.dto.FileUploadRequest
import vn.vietlife.fileservice.dto.request.DeleteAttachmentRequest
import vn.vietlife.fileservice.dto.request.SearchAttachmentRequest
import vn.vietlife.fileservice.entity.Attachment
import vn.vietlife.fileservice.service.StorageService
import vn.vietlife.minio.dto.ObjectFileDTO
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraint
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraintList
import java.util.*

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
        @RequestParam(name = "objectId") objectId: UUID,
        @RequestParam(name = "objectType") objectType: ObjectType,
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


    //New version

    // ========== Upload ==========
    @PostMapping("/local/upload")
    fun uploadLocalSingleFile(
        @RequestPart @FileUploadConstraint file: MultipartFile,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ) = BaseResponse(
        storageService.localSingleUpload(file, objectId, objectType)
    )

    @PostMapping("/local/multi-upload")
    fun uploadLocalMultipleFiles(
        @FileUploadConstraintList
        @RequestPart files: List<MultipartFile>,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ) = BaseResponse(
        storageService.localMultiUpload(files, objectId, objectType)
    )

    // ========== Copy ==========
    @PostMapping("/local/multi-copy")
    fun copyLocalMultipleFiles(
        @RequestParam srcObjectId: UUID,
        @RequestParam srcObjectType: ObjectType,
        @RequestParam dstObjectId: UUID,
        @RequestParam dstObjectType: ObjectType,
    ) = BaseResponse(
        storageService.copyLocalMultipleFiles(srcObjectId, srcObjectType, dstObjectId, dstObjectType)
    )

    @PostMapping("/local/multi-copy-attachment")
    fun copyLocalMultipleAttachments(
        @RequestParam srcAttachmentIds: Set<UUID>,
        @RequestParam dstObjectId: UUID,
        @RequestParam dstObjectType: ObjectType,
    ) = BaseResponse(
        storageService.copyLocalMultipleAttachments(srcAttachmentIds, dstObjectId, dstObjectType)
    )

    // ========== Edit ==========
    @PutMapping("/local/upload")
    fun editSingleFile(
        @RequestPart("file") @FileUploadConstraint file: MultipartFile,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ) = BaseResponse(storageService.editSingleFile(file, objectId, objectType))

    @PutMapping("/local/multi-upload")
    fun editMultipleFiles(
        @FileUploadConstraintList
        @RequestPart("files") files: List<MultipartFile>,
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
        @RequestParam(required = false) deletedIds: List<UUID>?,
    ) = BaseResponse(storageService.editMultipleFile(files, objectId, objectType, deletedIds))


    // ========== Delete ==========
    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID) = BaseResponse(storageService.deleteById(id))

    @DeleteMapping("/path/{path}")
    fun deleteByPath(@PathVariable path: String) = BaseResponse(storageService.deleteByPath(path))

    //Xóa tất cả file có id và path trong request
    @DeleteMapping
    fun delete(@RequestBody request: DeleteAttachmentRequest) = BaseResponse(storageService.delete(request))

    @DeleteMapping("/by-object-id-and-object-type")
    fun deleteByObjectIdAndObjectType(
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ) = BaseResponse(storageService.deleteByObjectIdAndObjectType(objectId, objectType))

    // ========== Search & Preview ==========
    @GetMapping("/search")
    fun searchAttachment(
        search: SearchAttachmentRequest,
        pageable: Pageable,
    ) =
        BaseResponse(storageService.searchAttachment(search, pageable))

    @GetMapping("/by-object-id-and-object-type")
    fun getByObjectIdAndObjectType(
        @RequestParam objectId: UUID,
        @RequestParam objectType: ObjectType,
    ) = BaseResponse(storageService.getByObjectIdAndObjectType(objectId, objectType))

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