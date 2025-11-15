package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.register.entity.RegisterOutsideDocumentEntity
import java.util.*

interface RegisterOutsideDocumentRepository : JpaRepository<RegisterOutsideDocumentEntity, UUID> {
    @Query(
        """
        SELECT 
            rod.id AS registerOutsideDocumentId,
            c.name AS outsideDocumentName,
            a.file_title AS attachmentName,
            a.public_url AS attachmentUrl,
            a.file_extension AS attachmentExtension,
            a.last_updated_at AS attachmentAt 
        FROM hms.register_outside_document rod
            JOIN hms.attachment a ON rod.id = a.object_id AND a.object_type = :objectType
            JOIN system.sys_group_category gc ON rod.outside_document = gc.id AND gc.is_deleted = FALSE AND gc.is_active = TRUE
            JOIN system.sys_category c ON gc.id = c.group_id AND c.is_active = TRUE AND c.is_deleted = FALSE
        WHERE rod.register_id = :registerId AND gc.code = :outsideDocumentGroup
    """, nativeQuery = true
    )
    fun findByRegisterId(
        registerId: UUID,
        objectType: ObjectType = ObjectType.REGISTER_OUTSIDE_DOCUMENT,
        outsideDocumentGroup: String = CategoryGroupCode.OUTSIDE_DOCUMENT.code
    ): List<RegisterOutsideDocumentEntity>
}