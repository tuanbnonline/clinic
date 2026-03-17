package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionPharmaProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionPharma
import java.util.*

interface PromotionPharmaRepository : JpaRepository<PromotionPharma, UUID> {
    fun deleteAllByProgramId(programId: UUID)

    @Query(
        """
        select
            ps.id as id,
            ps.program_id as programId,
            ps.pharma_group_id as pharmaGroupId,
            ps.pharma_id as pharmaId,
            ps.discount_rate as discountRate,
            sg.name as pharmaGroupName,
            s.name as pharmaName
        from hms.promotion_pharma ps
            left join system.sys_pharma s on ps.pharma_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_pharma_group sg on ps.pharma_group_id = sg.id and sg.is_deleted = false and s.is_active =true
        where ps.program_id = :programId
    """, nativeQuery = true
    )
    fun findAllByProgramId(programId: UUID, pageable: Pageable): Page<PromotionPharmaProjection>
}