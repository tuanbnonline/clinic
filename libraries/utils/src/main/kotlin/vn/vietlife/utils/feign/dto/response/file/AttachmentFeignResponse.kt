package vn.vietlife.utils.feign.dto.response.file

import vn.vietlife.core.constant.StorageType
import vn.vietlife.core.constant.file.ObjectType
import java.util.*

data class AttachmentFeignResponse(
    var id: UUID? = null,
    var objectType: ObjectType? = null,
    var objectId: UUID? = null,
    var fileName: String? = null,
    var fileTitle: String? = null,
    var fileExtension: String? = null,
    var fileSize: Long? = null,
    var storageType: StorageType = StorageType.LOCAL,
    var storagePath: String? = null,
    var storageUrl: String? = null,
    var publicUrl: String? = null,
    var objectIndex: Int? = null,
    var description: String? = null,
    var isDeleted: Boolean? = false,
)
