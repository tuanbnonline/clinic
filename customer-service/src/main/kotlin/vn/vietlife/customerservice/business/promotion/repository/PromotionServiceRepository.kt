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
            ps.id as id,
            ps.program_id as programId,
            ps.service_group_id as serviceGroupId,
            ps.service_id as serviceId,
            ps.discount_rate as discountRate,
            ps.discount_value as discountValue,
            sg.name as serviceGroupName,
            s.name as serviceName
        from hms.promotion_service ps
            left join system.sys_service s on ps.service_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_service_group sg on ps.service_group_id = sg.id and sg.is_deleted = false and s.is_active =true
        where ps.program_id = :programId
    """, nativeQuery = true
    )
    fun findAllByProgramId(programId: UUID, pageable: Pageable): Page<PromotionServiceProjection>
}