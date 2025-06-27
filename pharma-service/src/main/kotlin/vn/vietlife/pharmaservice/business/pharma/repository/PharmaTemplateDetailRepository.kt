package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateDetailProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail

interface PharmaTemplateDetailRepository : JpaRepository<PharmaTemplateDetail, Long> {
    @Query(
        """
            SELECT ptd.id                AS id,
                   ptd.pharma_id         AS pharmaId,
                   p.name                AS pharmaName,
                   ptd.total             AS total,
                   ptd.unit_id           AS unitId,
                   unit.name             AS unitName,
                   ptd.frequency         AS frequency,
                   frequency.name        AS frequencyName,
                   ptd.quantity_per_time AS quantityPerTime,
                   ptd.duration          AS duration,
                   ptd.note              AS note
            FROM hms.pharma_template_detail ptd
                     LEFT JOIN system.sys_pharma p ON p.id = ptd.pharma_id AND p.is_deleted = false AND p.is_active = true
                     LEFT JOIN system.sys_category unit
                               ON unit.id = ptd.unit_id AND unit.is_deleted = false AND unit.is_active = true
                     LEFT JOIN system.sys_category frequency
                               ON frequency.id = ptd.frequency AND frequency.is_deleted = false AND frequency.is_active = true
            WHERE ptd.pharma_template_id = :pharmaTemplateId
    """, nativeQuery = true
    )
    fun getPharmaTemplateDetails(pharmaTemplateId: Long): List<PharmaTemplateDetailProjection>

    fun findByPharmaTemplateId(pharmaTemplateId: Long): List<PharmaTemplateDetail>
}