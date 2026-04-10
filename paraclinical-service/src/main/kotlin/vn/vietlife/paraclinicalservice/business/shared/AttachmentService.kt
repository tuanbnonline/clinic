package vn.vietlife.paraclinicalservice.business.shared

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.util.*

@Component
class AttachmentService(
    private val fileClient: FileClient,
) {
    fun uploadMultiAttachFile(objectId: UUID, objectType: ObjectType, attachFiles: List<MultipartFile>?) {
        if (attachFiles?.isNotEmpty() == true) {
            fileClient.uploadLocalMultipleFiles(
                attachFiles,
                objectId,
                objectType
            ).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("uploadMultiFile.failed", "Quá trình upload file thất bại.")
            }
        }
    }

    //Cập nhật attachment bị xóa.
    fun updateMultiAttachment(objectId: UUID, objectType: ObjectType, attachmentIds: Set<UUID>?) {
        if (attachmentIds == null)
            return
        var cloudAttachmentIds = emptySet<UUID>()
        try {
            cloudAttachmentIds = fileClient.getByObjectIdAndObjectType(objectId, objectType).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("getByObjectIdAndObjectType.failed", "Lấy thông tin file đính kèm thất bại.")
                data?.map { it.id!! }?.toSet() ?: emptySet()
            }
        } catch (ex: RuntimeException) {
            ex.printStackTrace()
        }

        val deleteAttachmentIds = cloudAttachmentIds - attachmentIds

        deleteAttachmentIds.forEach { id ->
            fileClient.deleteById(id).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("deleteById.failed", "Quá trình xóa file thất bại.")
            }
        }
    }

    fun getAllAttachmentByObjectIdAndObjectType(objectId: UUID, objectType: ObjectType): List<AttachmentFeignResponse> {
        return try {
            fileClient.getByObjectIdAndObjectType(objectId, objectType).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("getByObjectIdAndObjectType.failed", "Lấy thông tin file đính kèm thất bại.")
                data ?: emptyList()
            }
        } catch (ex: RuntimeException) {
            ex.printStackTrace()
            return emptyList()
        }
    }

    fun copyMultiAttachment(srcAttachmentIds: Set<UUID>, dstObjectId: UUID, dstObjectType: ObjectType) {
        try {
            fileClient.copyLocalMultipleFiles(srcAttachmentIds, dstObjectId, dstObjectType).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("copyMultiAttachment.failed", "Sao chép file kết quả mẫu thất bại.")
            }
        } catch (ex: RuntimeException) {
            ex.printStackTrace()
        }
    }
}