package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership
import java.util.*

interface PromotionMembershipCardRepository : JpaRepository<PromotionMembership, UUID> {
    fun deleteAllByProgramId(programId: UUID)

    @Query(
        """
        SELECT new vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse(pv,v.name)
        FROM PromotionMembership pv
        LEFT JOIN MembershipCard v ON v.id = pv.membershipCardId
        WHERE pv.programId = :programId
    """
    )
    fun findByProgramId(programId: UUID): MutableList<PromotionMembershipResponse>

}