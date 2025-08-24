package vn.vietlife.fileservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.fileservice.entity.Attachment
import java.util.*

interface AttachmentRepository : JpaRepository<Attachment, UUID> {
    fun findByObjectIdAndObjectType(objectId: UUID, objectType: String): MutableList<Attachment>

}