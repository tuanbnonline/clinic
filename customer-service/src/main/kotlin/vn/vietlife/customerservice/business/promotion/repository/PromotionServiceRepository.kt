package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionServiceProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionService
import java.util.*

interface PromotionServiceRepository : JpaRepository<PromotionService, UUID> {
    fun deleteAllByProgramId(programId: UUID)

    @Query(
        """
        select
            ps.id AS id,
            ps.program_id AS programId,
            ps.service_group_id AS serviceGroupId,
            ps.service_id AS serviceId,
            ps.discount_rate AS discountRate,
            ps.discount_value AS discountValue,
            sg.name AS serviceGroupName,
            s.name AS serviceName
        FROM hms.promotion_service ps
            LEFT JOIN system.sys_service s ON ps.service_id = s.id AND s.is_deleted = false AND s.is_active = true
            LEFT JOIN system.sys_service_group sg ON ps.service_group_id = sg.id AND sg.is_deleted = false AND s.is_active =true
        WHERE ps.program_id = :programId
    """, nativeQuery = true
    )
    fun findAllByProgramId(programId: UUID, pageable: Pageable): Page<PromotionServiceProjection>
}