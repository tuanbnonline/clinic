package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.constant.PharmaTemplateType
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import java.util.*

interface PharmaTemplateRepository : JpaRepository<PharmaTemplate, UUID> {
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
                   emp.full_name    AS createdBy,
                   pt.created_at    AS createdAt
            FROM hms.pharma_template pt
                     LEFT JOIN system.sys_employee e ON e.id = pt.owner_id AND e.is_active = true AND e.is_deleted = false
                     LEFT JOIN system.sys_category c ON c.id = pt.speciality_id AND c.is_active = true AND c.is_deleted = false
                     LEFT JOIN system.sys_user u ON u.id = pt.created_by AND u.status = 'ACTIVE'::system.user_status
                     LEFT JOIN system.sys_employee emp ON emp.id = u.employee_id AND emp.is_deleted = false AND emp.is_active = true
            WHERE (:type IS NULL OR pt.type = :type) 
                AND pt.name ILIKE :pharmaTemplateName
                AND (:ownerId IS NULL OR pt.owner_id = :ownerId)    
        """, nativeQuery = true
    )
    fun searchPharmaTemplate(
        type: PharmaTemplateType?,
        pharmaTemplateName: String,
        ownerId: UUID?,
        pageable: Pageable
    ): Page<PharmaTemplateProjection>
}