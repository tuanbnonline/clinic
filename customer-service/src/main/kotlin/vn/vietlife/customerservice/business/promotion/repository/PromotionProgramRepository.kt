package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram

interface PromotionProgramRepository : JpaRepository<PromotionProgram, Long> {

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO(pp)
        from PromotionProgram pp
        where (coalesce(:#{#search.programName},null) is null or lower(pp.name) like concat('%',lower(:#{#search.programName}),'%'))
        and (coalesce(:#{#search.status},null) is null or pp.isActive = :#{#search.status})
    """
    )
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramDTO>
    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(
        id: Long,
    ): PromotionProgram?
}