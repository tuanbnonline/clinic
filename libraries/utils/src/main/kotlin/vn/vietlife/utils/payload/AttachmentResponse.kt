package vn.vietlife.utils.payload

import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import java.util.*

interface IAttachmentResponse {
    var id: UUID?
    var objectType: ObjectType?
    var objectId: UUID?
    var fileName: String?
    var fileTitle: String?
    var fileExtension: String?
    var fileSize: Long?
    var storageType: StorageType
    var storagePath: String?
    var storageUrl: String?
    var publicUrl: String?
    var objectIndex: Int?
    var description: String?
    var isDeleted: Boolean?
}
