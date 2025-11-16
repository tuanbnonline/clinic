package vn.vietlife.fileservice.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.fileservice.dto.request.SearchAttachmentRequest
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
    fun findAllByStoragePathInAndIdInAndIsDeleted(
        storagePaths: Collection<String>,
        ids: Collection<UUID>,
        isDeleted: Boolean = false,
    ): MutableList<Attachment>

    fun findAllByObjectIdAndObjectTypeAndIsDeleted(
        objectId: UUID,
        objectType: ObjectType,
        isDeleted: Boolean = false,
    ): MutableList<Attachment>

    fun findByIdInAndIsDeleted(ids: Set<UUID>, isDeleted: Boolean = false): List<Attachment>

    @Query(
        """
       select att 
        from Attachment att
        where att.isDeleted = false 
        and (coalesce(:#{#search.id},null) is null or att.id = :#{#search.id})
        and (coalesce(:#{#search.objectId},null) is null or att.objectId = :#{#search.objectId})
        and (coalesce(:#{#search.objectType},null) is null or att.objectType = :#{#search.objectType})
        and (coalesce(:#{#search.path},null) is null or att.storagePath = :#{#search.path})
    """
    )
    fun searchAttachment(search: SearchAttachmentRequest, pageable: Pageable): Page<Attachment>

}