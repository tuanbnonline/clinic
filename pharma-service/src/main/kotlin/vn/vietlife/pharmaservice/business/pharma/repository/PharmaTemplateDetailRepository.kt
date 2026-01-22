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
            SELECT ptd.id                           AS id,
                   ptd.pharma_id                    AS pharmaId,
                   p.name                           AS pharmaName,
                   p.pharma_class                   AS pharmaClass,
                   pc.name                          AS pharmaClassName,
                   ptd.total                        AS total,
                   ptd.route_id                     AS routeId,
                   ptd.unit_id                      AS unitId,
                   ptd.guide                        AS guide,
                   ptd.morning_frequency            AS morningFrequency,
                   ptd.morning_quantity_per_time    AS morningQuantityPerTime,
                   ptd.noon_frequency               AS noonFrequency,
                   ptd.noon_quantity_per_time       AS noonQuantityPerTime,
                   ptd.evening_frequency            AS eveningFrequency,
                   ptd.evening_quantity_per_time    AS eveningQuantityPerTime,
                   ptd.duration                     AS duration,
                   ptd.note                         AS note
            FROM hms.pharma_template_detail ptd
                 LEFT JOIN system.sys_pharma p ON p.id = ptd.pharma_id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_pharma_class pc ON p.pharma_class = pc.id AND pc.is_deleted = false AND pc.is_active = true
            WHERE ptd.pharma_template_id = :pharmaTemplateId AND ptd.is_deleted = false AND ptd.is_active = true
    """, nativeQuery = true
    )
    fun getPharmaTemplateDetails(pharmaTemplateId: UUID, pageable: Pageable): Page<PharmaTemplateDetailProjection>

    fun findByPharmaTemplateId(pharmaTemplateId: UUID): List<PharmaTemplateDetail>

    fun findByPharmaTemplateIdAndId(pharmaTemplateId: UUID, id: UUID): PharmaTemplateDetail?
}