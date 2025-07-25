package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership

interface PromotionMembershipCardRepository : JpaRepository<PromotionMembership, Long> {
    fun deleteAllByProgramId(programId: Long)

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse(pv,v.name)
        from PromotionMembership pv
        left join MembershipCard v on v.id = pv.membershipCardId
        where pv.programId = :programId
    """
    )
    fun findByProgramId(programId: Long): MutableList<PromotionMembershipResponse>

}