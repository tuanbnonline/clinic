package vn.vietlife.utils.feign.dto.response.file

import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import vn.vietlife.utils.payload.IAttachmentResponse
import java.util.*

data class AttachmentFeignResponse(
    override var id: UUID? = null,
    override var objectType: ObjectType? = null,
    override var objectId: UUID? = null,
    override var fileName: String? = null,
    override var fileTitle: String? = null,
    override var fileExtension: String? = null,
    override var fileSize: Long? = null,
    override var storageType: StorageType = StorageType.LOCAL,
    override var storagePath: String? = null,
    override var storageUrl: String? = null,
    override var publicUrl: String? = null,
    override var objectIndex: Int? = null,
    override var description: String? = null,
    override var isDeleted: Boolean? = false,
) : IAttachmentResponse