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
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse(pv,v.name)
        from PromotionMembership pv
        left join MembershipCard v on v.id = pv.membershipCardId
        where pv.programId = :programId
    """
    )
    fun findByProgramId(programId: UUID): MutableList<PromotionMembershipResponse>

    @Query(
        """
        select pm
        from PromotionMembership pm
         left join MembershipCard mc on pm.membershipCardId = mc.id
         left join MembershipSerial ms ON mc.id = ms.membershipId
        where ms.serial = :serial
    """
    )
    fun findByMembershipSerial(serial: String): PromotionMembership
}