package vn.vietlife.fileservice.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ObjectTypeEnumType
import vn.vietlife.core.config.enum.StorageTypeEnumType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import vn.vietlife.minio.dto.ObjectFileDTO
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "attachment")
class Attachment(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(ObjectTypeEnumType::class)
    @Column(columnDefinition = "hms.file_object_type")
    var objectType: ObjectType? = null,
    var objectId: UUID? = null,
    var fileName: String? = null,
    var fileTitle: String? = null,
    var fileExtension: String? = null,
    var fileSize: Long? = null,
    @Type(StorageTypeEnumType::class)
    @Column(columnDefinition = "hms.file_storage_type")
    var storageType: StorageType = StorageType.LOCAL,
    var storagePath: String? = null,
    var storageUrl: String? = null,
    var publicUrl: String? = null,
    var objectIndex: Int? = null,
    var description: String? = null,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
    companion object {
        fun fromObjectFile(objectFileDTO: ObjectFileDTO): Attachment {
            return Attachment(
                fileName = objectFileDTO.fileName,
                fileSize = objectFileDTO.fileSize,
                fileTitle = objectFileDTO.fileName?.let { getTitle(it) },
                storagePath = objectFileDTO.filePath,
                fileExtension = objectFileDTO.fileName?.let { getExtension(it) }
            )
        }

        private fun getExtension(fileName: String): String {
            return fileName.substringAfterLast('.')
        }

        private fun getTitle(fileName: String): String {
            return fileName.substringBeforeLast('.')
        }
    }
}