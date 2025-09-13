package vn.vietlife.fileservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.fileservice.entity.Attachment
import java.util.*

interface AttachmentRepository : JpaRepository<Attachment, UUID> {
    fun findByObjectIdAndObjectTypeAndIsDeleted(
        objectId: UUID,
        objectType: ObjectType,
        isDeleted: Boolean = false,
    ): List<Attachment>

    fun findFirstByStoragePathAndIsDeleted(storagePath: String, isDeleted: Boolean = false): Attachment?
    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): Attachment?

}