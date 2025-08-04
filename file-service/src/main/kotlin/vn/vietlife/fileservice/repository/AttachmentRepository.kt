package vn.vietlife.fileservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.fileservice.entity.Attachment

interface AttachmentRepository : JpaRepository<Attachment, Long> {
    fun findByObjectIdAndObjectType(objectId: Long, objectType: FileObjectType): MutableList<Attachment>

}