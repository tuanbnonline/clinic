package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateDetailProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import java.util.*

interface PharmaTemplateDetailRepository : JpaRepository<PharmaTemplateDetail, UUID> {
    @Query(
        """
            SELECT ptd.id                   AS id,
                   ptd.pharma_id            AS pharmaId,
                   p.name                   AS pharmaName,
                   ptd.total                AS total,
                   ptd.route_id             AS routeId,
                   ptd.unit_id              AS unitId,
                   ptd.frequency            AS frequency,
                   ptd.frequency_quantity   AS frequencyQuantity,
                   ptd.quantity_per_time    AS quantityPerTime,
                   ptd.duration             AS duration,
                   ptd.note                 AS note
            FROM hms.pharma_template_detail ptd
                     LEFT JOIN system.sys_pharma p ON p.id = ptd.pharma_id AND p.is_deleted = false AND p.is_active = true
            WHERE ptd.pharma_template_id = :pharmaTemplateId AND ptd.is_deleted = false AND ptd.is_active = true
    """, nativeQuery = true
    )
    fun getPharmaTemplateDetails(pharmaTemplateId: UUID, pageable: Pageable): Page<PharmaTemplateDetailProjection>

    fun findByPharmaTemplateId(pharmaTemplateId: UUID): List<PharmaTemplateDetail>

    fun findByPharmaTemplateIdAndId(pharmaTemplateId: UUID, id: UUID): PharmaTemplateDetail?
}