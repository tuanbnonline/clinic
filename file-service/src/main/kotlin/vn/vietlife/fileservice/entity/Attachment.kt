package vn.vietlife.fileservice.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType
import java.time.LocalDateTime

@Entity
@Table(name = "attachment")
class Attachment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Enumerated(EnumType.STRING)
    var objectType: FileObjectType?,
    var objectId: Long?,
    var fileName: String?,
    var fileTitle: String?,
    var fileExtension: String?,
    var fileSize: Long?,
    @Enumerated(EnumType.STRING)
    var storageType: StorageType = StorageType.LOCAL,
    var storagePath: String?,
    var storageUrl: String? = null,
    var objectIndex: Long? = null,
    var description: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var isDeleted: Boolean? = false,
) {
}