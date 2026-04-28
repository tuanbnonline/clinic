package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import java.util.*

interface PharmaTemplateRepository : JpaRepository<PharmaTemplate, UUID>, PharmaTemplateRepositoryCustom {
    @Query(
        """
            SELECT pt.id            AS id,
                   pt.protocol_id   AS protocolId,
                   pt.type          AS type,
                   pt.pharma_type   AS pharmaType,
                   pt.code          AS code,
                   pt.name          AS name,
                   pt.is_private    AS isPrivate,
                   pt.scope         AS scope,
                   pt.owner_id      AS ownerId,
                   e.full_name      AS ownerName,
                   pt.speciality_id AS specialityId,
                   c.name           AS specialityName,
                   pt.note          AS note,
                   ee.full_name     AS createdBy,
                   pt.created_at    AS createdAt
            FROM hms.pharma_template pt
                     LEFT JOIN system.sys_employee e ON e.id = pt.owner_id AND e.is_active = true AND e.is_deleted = false
                     LEFT JOIN system.sys_category c ON c.id = pt.speciality_id AND c.is_active = true AND c.is_deleted = false
                     LEFT JOIN system.sys_user u ON u.id = pt.created_by AND u.status = CAST(:userStatus as system.user_status)
                     LEFT JOIN system.sys_employee ee ON ee.id = u.employee_id AND ee.is_active = true AND ee.is_deleted = false
            WHERE (:type IS NULL OR pt.type = cast(:#{#type.name} as hms.pharma_template_type) )
                AND pt.name ILIKE :pharmaTemplateName
                AND (:ownerId IS NULL OR pt.owner_id = :ownerId)    
                AND pt.is_deleted = false
                AND (:hasAllowedIds = FALSE OR pt.id IN (:allowedIds))
        """, nativeQuery = true
    )
    fun searchPharmaTemplate(
        type: PharmaTemplateType?,
        pharmaTemplateName: String,
        ownerId: UUID?,
        hasAllowedIds: Boolean,
        allowedIds: List<UUID>,
        userStatus: String,
        pageable: Pageable
    ): Page<PharmaTemplateProjection>
}