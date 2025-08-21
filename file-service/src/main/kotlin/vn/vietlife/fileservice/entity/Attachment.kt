package vn.vietlife.fileservice.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.core.constant.StorageType
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "attachment")
class Attachment(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var objectType: String? = null,
    var objectId: UUID?,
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