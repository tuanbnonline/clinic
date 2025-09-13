package vn.vietlife.fileservice.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.StorageType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.minio.dto.ObjectFileDTO
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "attachment")
class Attachment(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Enumerated(EnumType.STRING)
    var objectType: ObjectType? = null,
    var objectId: UUID? = null,
    var fileName: String? = null,
    var fileTitle: String? = null,
    var fileExtension: String? = null,
    var fileSize: Long? = null,
    @Enumerated(EnumType.STRING)
    var storageType: StorageType = StorageType.LOCAL,
    var storagePath: String? = null,
    var storageUrl: String? = null,
    var objectIndex: Long? = null,
    var description: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var isDeleted: Boolean? = false,
) {
    companion object {
        fun fromObjectFile(objectFileDTO: ObjectFileDTO): Attachment {
            return Attachment(
                fileName = objectFileDTO.fileName,
                fileSize = objectFileDTO.fileSize,
                storagePath = objectFileDTO.filePath,
                fileExtension = objectFileDTO.fileName?.let { getExtension(it) }
            )
        }

        private fun getExtension(fileName: String): String {
            return fileName.substringAfterLast('.')
        }
    }
}