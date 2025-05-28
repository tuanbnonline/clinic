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
            left join (
                select v1.code as code, min(v1.version) AS max_version
                from MembershipCard v1
                group by v1.code
            ) v_max on pv.membershipCardCode = v_max.code
        left join MembershipCard v on v.code = v_max.code and v.version = v_max.max_version
        where pv.programId = :programId
    """
    )
    fun findByProgramId(programId: Long): MutableList<PromotionMembershipResponse>

}