package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgram
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram

interface PromotionProgramRepository : JpaRepository<PromotionProgram, Long> {

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO(pp)
        from PromotionProgram pp
        
    """
    )
    fun search(search: SearchPromotionProgram, pageable: Pageable): Page<PromotionProgramDTO>
    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(
        id: Long,
    ): PromotionProgram?
}