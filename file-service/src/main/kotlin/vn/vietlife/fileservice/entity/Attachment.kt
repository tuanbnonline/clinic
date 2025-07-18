package vn.vietlife.fileservice.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.fileservice.constants.ObjectType
import vn.vietlife.fileservice.constants.StorageType
import java.time.LocalDateTime

@Entity
@Table(name = "attachment")
data class Attachment(
    @Id
    val id: Long?,
    val objectType: ObjectType?,
    val objectId: Long?,
    val fileName: String?,
    val fileTitle: String?,
    val fileExtension: String?,
    val fileSize: Long?,
    val storageType: StorageType = StorageType.LOCAL,
    val storagePath: String?,
    val storageUrl: String?,
    val objectIndex: Long?,
    val description: String?,
    val lastUpdatedAt: LocalDateTime?,
    val lastUpdatedBy: Long?,
    val isDeleted: Boolean? = false,
) {
}